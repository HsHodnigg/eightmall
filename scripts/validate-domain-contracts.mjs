import fs from "node:fs";
import { fileURLToPath } from "node:url";
import path from "node:path";

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const rootDir = path.resolve(scriptDir, "..");
const contractPath = path.join(rootDir, "docs", "contracts", "custom-demand-status.contract.json");

function readFile(relativePath) {
  return fs.readFileSync(path.join(rootDir, relativePath), "utf8");
}

function fail(message) {
  throw new Error(message);
}

function normalizeList(values) {
  return values.map((value) => value.trim()).filter(Boolean);
}

function parseJsonArrayFile(relativePath, key) {
  const content = JSON.parse(readFile(relativePath));
  const value = content[key];
  if (!Array.isArray(value)) {
    fail(`${relativePath} 缺少数组字段 ${key}`);
  }
  return value;
}

function parseTsConstArray(relativePath, exportName) {
  const content = readFile(relativePath);
  const pattern = new RegExp(`export const ${exportName} = \\[(.*?)\\] as const;`, "s");
  const match = content.match(pattern);
  if (!match) {
    fail(`${relativePath} 中未找到 ${exportName}`);
  }
  const inlineValues = Array.from(match[1].matchAll(/"([^"]+)"/g), (item) => item[1]);
  if (inlineValues.length > 0) {
    return inlineValues;
  }
  const spreadMatch = match[1].match(/\.\.\.([A-Z0-9_]+)/);
  if (!spreadMatch) {
    fail(`${relativePath} 中的 ${exportName} 不是可解析的字面量数组`);
  }
  return parseTsConstArray(relativePath, spreadMatch[1]);
}

function parseJavaList(relativePath, fieldName) {
  const content = readFile(relativePath);
  const pattern = new RegExp(`public static final List<String> ${fieldName} = List\\.of\\((.*?)\\);`, "s");
  const match = content.match(pattern);
  if (!match) {
    fail(`${relativePath} 中未找到 ${fieldName}`);
  }
  return Array.from(match[1].matchAll(/[A-Z_]+/g), (item) => item[0].toLowerCase());
}

function parseSchemaRow(relativePath) {
  const content = readFile(relativePath);
  const match = content.match(/\| status \| varchar\(30\) \| (`[^`]+`(?: \/ `[^`]+`)*) \|/);
  if (!match) {
    fail(`${relativePath} 中未找到需求单 status 定义行`);
  }
  return Array.from(match[1].matchAll(/`([^`]+)`/g), (item) => item[1]);
}

function parseSchemaBullets(relativePath) {
  const content = readFile(relativePath);
  const match = content.match(/### 5\.1 需求单状态\s+([\s\S]*?)\n### 5\.2 /);
  if (!match) {
    fail(`${relativePath} 中未找到 5.1 需求单状态章节`);
  }
  return Array.from(match[1].matchAll(/- `([^`]+)`/g), (item) => item[1]);
}

function parseSqlComment(relativePath) {
  const content = readFile(relativePath);
  const match = content.match(/COMMENT '状态：([^']+)'/);
  if (!match) {
    fail(`${relativePath} 中未找到状态注释`);
  }
  return normalizeList(match[1].split("/"));
}

function assertExactMatch(name, actual, expected) {
  const actualText = JSON.stringify(actual);
  const expectedText = JSON.stringify(expected);
  if (actualText !== expectedText) {
    fail(`${name} 不一致。\n期望: ${expectedText}\n实际: ${actualText}`);
  }
}

function main() {
  const expectedStatuses = parseJsonArrayFile("docs/contracts/custom-demand-status.contract.json", "statusOrder");
  const expectedChecklistCoverage = parseJsonArrayFile(
    "docs/contracts/custom-demand-status.contract.json",
    "minimumChecklistCoverage",
  );

  const checks = [
    {
      name: "db-schema 状态行",
      actual: parseSchemaRow("docs/db-schema-commercial-v2.md"),
    },
    {
      name: "db-schema 推荐状态",
      actual: parseSchemaBullets("docs/db-schema-commercial-v2.md"),
    },
    {
      name: "SQL 状态注释",
      actual: parseSqlComment("server/src/main/resources/sql/custom_demand.sql"),
    },
    {
      name: "后端状态常量",
      actual: parseJavaList("server/src/main/java/com/eightmall/common/constants/CustomDemandStatus.java", "ALL"),
    },
    {
      name: "后台 Web 状态定义",
      actual: parseTsConstArray("admin-web/src/types/api.ts", "CUSTOM_DEMAND_STATUS_VALUES"),
    },
    {
      name: "小程序状态定义",
      actual: parseTsConstArray("miniprogram/src/types/demand.ts", "CUSTOM_DEMAND_STATUS_VALUES"),
    },
    {
      name: "小程序状态流程",
      actual: parseTsConstArray("miniprogram/src/types/demand.ts", "CUSTOM_DEMAND_STATUS_FLOW"),
    },
  ];

  for (const check of checks) {
    assertExactMatch(check.name, check.actual, expectedStatuses);
  }

  const checklistContent = readFile("docs/checklist-phase2-commercial-v2.md");
  const checklistMatch = checklistContent.match(/说明：至少覆盖 ([^。]+)。/);
  if (!checklistMatch) {
    fail("docs/checklist-phase2-commercial-v2.md 中未找到需求单状态最低覆盖描述");
  }
  const checklistStatuses = Array.from(checklistMatch[1].matchAll(/`([^`]+)`/g), (item) => item[1]);
  assertExactMatch("checklist 最低覆盖状态", checklistStatuses, expectedChecklistCoverage);

  console.log("Domain contracts are valid.");
}

main();
