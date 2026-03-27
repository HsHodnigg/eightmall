import fs from "node:fs";
import { fileURLToPath } from "node:url";
import path from "node:path";

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const rootDir = path.resolve(scriptDir, "..");

function readFile(relativePath) {
  return fs.readFileSync(path.join(rootDir, relativePath), "utf8");
}

function readJson(relativePath) {
  return JSON.parse(readFile(relativePath));
}

function fail(message) {
  throw new Error(message);
}

function escapeRegExp(value) {
  return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

function normalizeList(values) {
  return values.map((value) => value.trim()).filter(Boolean);
}

function assertExactMatch(name, actual, expected) {
  const actualText = JSON.stringify(actual);
  const expectedText = JSON.stringify(expected);
  if (actualText !== expectedText) {
    fail(`${name} 不一致。\n期望: ${expectedText}\n实际: ${actualText}`);
  }
}

function assertEqual(name, actual, expected) {
  if (actual !== expected) {
    fail(`${name} 不一致。\n期望: ${expected}\n实际: ${actual}`);
  }
}

function assertIncludes(relativePath, expectedText) {
  const content = readFile(relativePath);
  if (!content.includes(expectedText)) {
    fail(`${relativePath} 中未找到预期内容: ${expectedText}`);
  }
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
  const constantMap = Object.fromEntries(
    Array.from(
      content.matchAll(/public static final String ([A-Z0-9_]+) = "([^"]+)";/g),
      (item) => [item[1], item[2]],
    ),
  );
  return normalizeList(match[1].split(",")).map((item) => {
    const trimmed = item.trim();
    if (trimmed.startsWith('"') && trimmed.endsWith('"')) {
      return trimmed.slice(1, -1);
    }
    return constantMap[trimmed] ?? trimmed.toLowerCase();
  });
}

function extractSection(content, startHeading, endHeading) {
  const pattern = new RegExp(`${escapeRegExp(startHeading)}([\\s\\S]*?)${escapeRegExp(endHeading)}`, "s");
  const match = content.match(pattern);
  if (!match) {
    fail(`未找到章节 ${startHeading}`);
  }
  return match[1];
}

function parseSchemaStatusRow(relativePath, startHeading, endHeading) {
  const section = extractSection(readFile(relativePath), startHeading, endHeading);
  const match = section.match(/\| status \| varchar\(30\) \| (`[^`]+`(?: \/ `[^`]+`)*) \|/);
  if (!match) {
    fail(`${relativePath} 中未找到 ${startHeading} 的 status 定义行`);
  }
  return Array.from(match[1].matchAll(/`([^`]+)`/g), (item) => item[1]);
}

function parseBulletsSection(relativePath, startHeading, endHeading) {
  const section = extractSection(readFile(relativePath), startHeading, endHeading);
  return Array.from(section.matchAll(/- `([^`]+)`/g), (item) => item[1]);
}

function parseSqlComment(relativePath) {
  const content = readFile(relativePath);
  const match = content.match(/COMMENT '状态：([^']+)'/);
  if (!match) {
    fail(`${relativePath} 中未找到状态注释`);
  }
  return normalizeList(match[1].split("/"));
}

function validateCustomDemandContract() {
  const contract = readJson("docs/contracts/custom-demand-status.contract.json");
  const expectedStatuses = contract.statusOrder;

  const checks = [
    {
      name: "需求单 db-schema 状态行",
      actual: parseSchemaStatusRow(
        "docs/db-schema-commercial-v2.md",
        "## 4.1 `custom_demands`",
        "## 4.2 `custom_demand_files`",
      ),
    },
    {
      name: "需求单 db-schema 推荐状态",
      actual: parseBulletsSection(
        "docs/db-schema-commercial-v2.md",
        "### 5.1 需求单状态",
        "### 5.2 报价单状态",
      ),
    },
    {
      name: "需求单 SQL 状态注释",
      actual: parseSqlComment("server/src/main/resources/sql/custom_demand.sql"),
    },
    {
      name: "需求单后端状态常量",
      actual: parseJavaList("server/src/main/java/com/eightmall/common/constants/CustomDemandStatus.java", "ALL"),
    },
    {
      name: "需求单后台 Web 状态定义",
      actual: parseTsConstArray("admin-web/src/types/api.ts", "CUSTOM_DEMAND_STATUS_VALUES"),
    },
    {
      name: "需求单小程序状态定义",
      actual: parseTsConstArray("miniprogram/src/types/demand.ts", "CUSTOM_DEMAND_STATUS_VALUES"),
    },
    {
      name: "需求单小程序状态流程",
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
  assertExactMatch("需求单 checklist 最低覆盖状态", checklistStatuses, contract.minimumChecklistCoverage);
}

function validateMeasureAppointmentContract() {
  const contract = readJson("docs/contracts/measure-appointment-status.contract.json");
  const expectedStatuses = contract.statusOrder;

  const checks = [
    {
      name: "预约 db-schema 状态行",
      actual: parseSchemaStatusRow(
        "docs/db-schema-commercial-v2.md",
        "## 4.3 `measure_appointments`",
        "## 4.4 `quotations`",
      ),
    },
    {
      name: "预约 db-schema 推荐状态",
      actual: parseBulletsSection(
        "docs/db-schema-commercial-v2.md",
        "### 5.3 量尺预约状态",
        "### 5.4 定制订单履约状态",
      ),
    },
    {
      name: "预约 SQL 状态注释",
      actual: parseSqlComment("server/src/main/resources/sql/measure_appointment.sql"),
    },
    {
      name: "预约后端状态常量",
      actual: parseJavaList("server/src/main/java/com/eightmall/common/constants/MeasureAppointmentStatus.java", "ALL"),
    },
    {
      name: "预约后台 Web 状态定义",
      actual: parseTsConstArray("admin-web/src/types/api.ts", "MEASURE_APPOINTMENT_STATUS_VALUES"),
    },
    {
      name: "预约小程序状态定义",
      actual: parseTsConstArray("miniprogram/src/types/appointment.ts", "APPOINTMENT_STATUS_VALUES"),
    },
  ];

  for (const check of checks) {
    assertExactMatch(check.name, check.actual, expectedStatuses);
  }

  assertExactMatch(
    "预约契约时间段",
    contract.timeSlots,
    parseTsConstArray("miniprogram/src/types/appointment.ts", "TIME_SLOT_VALUES"),
  );
  assertExactMatch(
    "预约后端旧时间段常量",
    parseJavaList("server/src/main/java/com/eightmall/common/constants/MeasureAppointmentStatus.java", "TIME_SLOTS_LEGACY"),
    contract.timeSlots,
  );

  assertEqual("预约自动创建初始状态", contract.autoCreation.initialStatus, "pending");
  assertEqual("预约自动创建后的需求单状态", contract.autoCreation.sideEffect.demandStatus, "new");
  assertEqual("预约确认联动的需求单状态", contract.demandSync.onConfirmed.demandStatus, "measuring_scheduled");
  assertEqual("预约完成联动的需求单状态", contract.demandSync.onCompleted.demandStatus, "measuring_done");
  assertEqual(
    "预约取消回退的需求单状态",
    contract.demandSync.onCancelledWithoutActiveAppointment.demandStatus,
    "contacted",
  );

  assertIncludes("docs/requirements-commercial-v2.md", "自动创建预约时，需求单状态保持 `new`（待跟进）");
  assertIncludes(
    "docs/requirements-commercial-v2.md",
    "后台将预约从 `pending` 更新为 `confirmed` 时：需求单自动从 `new/contacted` 推进到 `measuring_scheduled`",
  );
  assertIncludes(
    "docs/requirements-commercial-v2.md",
    "后台取消一个已 `confirmed` 的预约，且当前需求单下没有新的有效预约时：需求单自动回退到 `contacted`",
  );
  assertIncludes("docs/api-commercial-v2.md", "但需求单状态仍保持 `new`");
  assertIncludes("docs/api-commercial-v2.md", "自动从 `new/contacted` 推进到 `measuring_scheduled`");
  assertIncludes("docs/api-commercial-v2.md", "需求单自动回退到 `contacted`");
  assertIncludes("docs/checklist-phase2-commercial-v2.md", "自动创建预约时，需求单状态保持 new");
  assertIncludes(
    "docs/checklist-phase2-commercial-v2.md",
    "后台把预约从 pending 更新为 confirmed → 需求单自动从 new/contacted 推进到 measuring_scheduled",
  );
  assertIncludes(
    "docs/checklist-phase2-commercial-v2.md",
    "后台取消一个 confirmed 预约且无新的有效预约 → 需求单自动回退到 contacted",
  );
}

function main() {
  validateCustomDemandContract();
  validateMeasureAppointmentContract();
  console.log("Domain contracts are valid.");
}

main();
