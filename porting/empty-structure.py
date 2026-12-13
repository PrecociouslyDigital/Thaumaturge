"""Writes a gzipped structure template that holds one air block, for a game test that needs no blocks.

Usage: empty-structure.py <output .nbt path>
"""

import gzip
import struct
import sys

DATA_VERSION_1_20_1 = 3465
TAG_END, TAG_INT, TAG_STRING, TAG_LIST, TAG_COMPOUND = 0, 3, 8, 9, 10


def name(text):
    raw = text.encode()
    return struct.pack(">H", len(raw)) + raw


def named(tag, key, payload):
    return bytes([tag]) + name(key) + payload


def int_list(values):
    return bytes([TAG_INT]) + struct.pack(">i", len(values)) + b"".join(struct.pack(">i", v) for v in values)


def compound_list(compounds):
    return bytes([TAG_COMPOUND]) + struct.pack(">i", len(compounds)) + b"".join(c + bytes([TAG_END]) for c in compounds)


root = b"".join([
    named(TAG_INT, "DataVersion", struct.pack(">i", DATA_VERSION_1_20_1)),
    named(TAG_LIST, "size", int_list([1, 1, 1])),
    named(TAG_LIST, "palette", compound_list([named(TAG_STRING, "Name", name("minecraft:air"))])),
    named(TAG_LIST, "blocks", compound_list([
        named(TAG_LIST, "pos", int_list([0, 0, 0])) + named(TAG_INT, "state", struct.pack(">i", 0))])),
    named(TAG_LIST, "entities", bytes([TAG_END]) + struct.pack(">i", 0)),
])

with gzip.open(sys.argv[1], "wb") as out:
    out.write(named(TAG_COMPOUND, "", root + bytes([TAG_END])))
