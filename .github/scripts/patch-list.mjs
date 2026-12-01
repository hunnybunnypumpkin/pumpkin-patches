import { readFileSync, writeFileSync } from 'node:fs';

const [listPath, readmePath = 'README.md'] = process.argv.slice(2);
const START = '<!-- patches:start -->';
const END = '<!-- patches:end -->';

const readme = readFileSync(readmePath, 'utf8');
const start = readme.indexOf(START);
const end = readme.indexOf(END);
if (start < 0 || end < start) {
	console.log(`${readmePath} has no ${START} ... ${END} section, leaving it as it is`);
	process.exit(0);
}

const raw = JSON.parse(readFileSync(listPath, 'utf8'));
const patches = Array.isArray(raw?.patches)
	? raw.patches
	: Array.isArray(raw?.releases?.[0]?.patches)
		? raw.releases[0].patches
		: null;

if (!patches) {
	throw new Error('Unsupported patches JSON format');
}

const escapeHtml = (text) =>
	String(text ?? '')
		.replaceAll('&', '&')
		.replaceAll('<', '<')
		.replaceAll('>', '>');

const cell = (text) =>
	escapeHtml(text)
		.replaceAll('\\', '\\\\')
		.replaceAll('`', '\\`')
		.replaceAll('*', '\\*')
		.replaceAll('_', '\\_')
		.replaceAll('[', '\\[')
		.replaceAll(']', '\\]')
		.replaceAll('|', '\\|')
		.replaceAll(/\r?\n/g, '<br>');

const groups = new Map();
for (const patch of patches) {
	if (patch.hidden) continue;

	const compatibility = patch.compatibility;
	if (!compatibility) {
		throw new Error(`Missing compatibility for patch: ${patch.id ?? patch.name}`);
	}

	if (compatibility.kind === 'universal') {
		const list = groups.get(null) ?? [];
		list.push({ patch, versions: [] });
		groups.set(null, list);
	} else if (compatibility.kind === 'packages') {
		const pkgs = compatibility.packages ?? [];
		if (pkgs.length === 0) {
			throw new Error(`No compatible packages for patch: ${patch.id ?? patch.name}`);
		}
		for (const entry of pkgs) {
			const pkg = entry.package;
			const versions = Array.isArray(entry.versions) ? entry.versions : [];
			const list = groups.get(pkg) ?? [];
			list.push({ patch, versions });
			groups.set(pkg, list);
		}
	} else {
		throw new Error(`Unknown compatibility kind "${compatibility.kind}" for patch: ${patch.id ?? patch.name}`);
	}
}

const compareText = (a, b) => a.localeCompare(b, undefined, { sensitivity: 'base' });

const sortedKeys = [...groups.keys()].sort((a, b) => {
	if (a === b) return 0;
	if (a === null) return 1;
	if (b === null) return -1;
	return compareText(a, b);
});

const tables = sortedKeys
	.map((pkg) => {
		const heading = pkg === null ? '<strong>Universal</strong>' : `<code>${escapeHtml(pkg)}</code>`;
		const rows = [...(groups.get(pkg) ?? [])]
			.sort((a, b) => {
				const byName = compareText(a.patch.name ?? '', b.patch.name ?? '');
				if (byName !== 0) return byName;
				return String(a.patch.id ?? '').localeCompare(String(b.patch.id ?? ''));
			})
			.map(({ patch, versions }) => {
				const pins = versions.length > 0 ? versions.join(', ') : 'None';
				return `| ${cell(patch.name)} | ${cell(patch.description)} | ${cell(pins)} |`;
			});

		const countLabel = rows.length === 1 ? '1 patch' : `${rows.length} patches`;
		return [
			'<details>',
			`<summary>${heading} (${countLabel})</summary>`,
			'',
			'| Name | Description | Version pins |',
			'| --- | --- | --- |',
			...rows,
			'',
			'</details>',
		].join('\n');
	})
	.join('\n\n');

const body = tables ? `\n\n${tables}\n\n` : '\n\n';
writeFileSync(readmePath, `${readme.slice(0, start + START.length)}${body}${readme.slice(end)}`);