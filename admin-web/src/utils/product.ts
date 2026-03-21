export function fenToYuan(value?: number | null) {
  if (value === null || value === undefined) {
    return "-";
  }
  return (value / 100).toFixed(2);
}

export function yuanToFen(value?: number | null) {
  if (value === null || value === undefined || Number.isNaN(value)) {
    return undefined;
  }
  return Math.round(value * 100);
}

export function splitMultilineText(value?: string) {
  if (!value) {
    return [];
  }
  return value
    .split(/\r?\n/)
    .map((item) => item.trim())
    .filter(Boolean);
}

export function joinMultilineText(values?: string[]) {
  if (!values?.length) {
    return "";
  }
  return values.join("\n");
}
