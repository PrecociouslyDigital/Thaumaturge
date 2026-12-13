"""Sorts test classes by how they fared on a plain JVM, from Gradle's JUnit XML reports.

Usage: classify-tests.py <test-results dir> <output dir>

A plain JVM cannot bootstrap Forge-patched Minecraft. A test that touches the game there fails with one of a few
bootstrap errors. This script puts each test class in one of three lists:
  pure.txt        every test passed, so the class runs under Gradle's test task;
  needs-forge.txt at least one test failed with a bootstrap error;
  failing.txt     at least one test failed some other way, which needs a human read.
It also writes causes.tsv, one row per failed test with the first line of its failure, and prints the counts.
"""

import pathlib
import re
import sys
import xml.etree.ElementTree as ET

# First lines of failures that mean the test needs a running game, not that the test is wrong.
BOOTSTRAP = re.compile(
    r"ExceptionInInitializerError"
    r"|NoClassDefFoundError: Could not initialize class"
    r"|Not bootstrapped"
    r"|Bootstrap"
    r"|EventListenerHelper|ListenerList|EventBus"
    r"|Cannot get config value before config is loaded"
    r"|Registry .* not present|Registry Object not present|not registered yet|Unbound values in registry"
    r"|ModList|FMLLoader|FMLEnvironment|ModLoadingContext"
    r"|RenderSystem|GLFW|LWJGL"
)


def main():
    results = pathlib.Path(sys.argv[1])
    out = pathlib.Path(sys.argv[2])
    out.mkdir(parents=True, exist_ok=True)
    classes = {}
    causes = []
    for report in sorted(results.glob("TEST-*.xml")):
        suite = ET.parse(report).getroot()
        for case in suite.iter("testcase"):
            cls = case.get("classname")
            state = classes.setdefault(cls, set())
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is None:
                state.add("pass" if case.find("skipped") is None else "skip")
                continue
            text = (problem.get("message") or "") + "\n" + (problem.text or "")
            first = (problem.get("type") or "") + ": " + text.strip().splitlines()[0] if text.strip() else ""
            kind = "forge" if BOOTSTRAP.search(text) else "fail"
            state.add(kind)
            causes.append((cls, case.get("name"), kind, first[:300].replace("\t", " ")))
    lists = {"pure": [], "needs-forge": [], "failing": []}
    for cls, state in sorted(classes.items()):
        if "forge" in state:
            lists["needs-forge"].append(cls)
        elif "fail" in state:
            lists["failing"].append(cls)
        else:
            lists["pure"].append(cls)
    for name, entries in lists.items():
        (out / f"{name}.txt").write_text("".join(c + "\n" for c in entries))
    (out / "causes.tsv").write_text("".join("\t".join(row) + "\n" for row in causes))
    print(" ".join(f"{name}={len(entries)}" for name, entries in lists.items()), f"classes={len(classes)}")


main()
