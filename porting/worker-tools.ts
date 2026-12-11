// The only two commands a burn-down worker may run. worker.sh loads this file and gives the worker no bash tool.
import { execFile } from "node:child_process";
import type { ExtensionAPI } from "@earendil-works/pi-coding-agent";
import { Type } from "typebox";

const portingDir = process.env.PORTING_DIR!;
const batchFiles = process.env.PORTING_BATCH_FILES!;
const base = process.env.PORTING_BASE!;

function run(command: string, args: string[], cwd: string): Promise<string> {
	return new Promise((resolve) => {
		execFile(command, args, { cwd, maxBuffer: 16 * 1024 * 1024 }, (_error, stdout, stderr) => {
			resolve(`${stdout}${stderr}`.trim() || "(no output)");
		});
	});
}

export default function (pi: ExtensionAPI) {
	pi.registerTool({
		name: "api",
		label: "1.20.1 API",
		description:
			"Prints the Forge 1.20.1 signatures of a class, for example net.minecraft.world.level.block.Block. Nested classes use $, for example net.minecraftforge.event.TickEvent$LevelTickEvent.",
		parameters: Type.Object({
			className: Type.String({ description: "Fully qualified class name" }),
		}),
		async execute(_id, params) {
			const text = await run(`${portingDir}/api.sh`, [params.className], process.cwd());
			return { content: [{ type: "text", text }], details: {} };
		},
	});

	pi.registerTool({
		name: "check",
		label: "Check batch",
		description:
			"Compiles the mod and checks your edits against the batch rules. Prints each problem, or PASS when the batch is done.",
		parameters: Type.Object({}),
		async execute() {
			const text = await run(`${portingDir}/check-batch.sh`, [batchFiles, base], process.cwd());
			return { content: [{ type: "text", text }], details: {} };
		},
	});
}
