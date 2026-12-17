import { GeneratedUISchema, MAX_TOTAL_NODES, MAX_TREE_DEPTH, propSchemas } from '../registry/componentSchemas';
import type { GeneratedUI, UINode } from '../types/ui.types';

export interface ValidationResult {
  valid: boolean;
  data?: GeneratedUI;
  errors: string[];
}

function validateNodeTree(
  node: UINode,
  depth: number,
  seenIds: Set<string>,
  counter: { count: number },
  errors: string[],
): void {
  if (depth > MAX_TREE_DEPTH) {
    errors.push(`Maximum tree depth (${MAX_TREE_DEPTH}) exceeded at node "${node.id}"`);
    return;
  }

  counter.count += 1;
  if (counter.count > MAX_TOTAL_NODES) {
    errors.push(`Maximum node count (${MAX_TOTAL_NODES}) exceeded`);
    return;
  }

  if (seenIds.has(node.id)) {
    errors.push(`Duplicate node id "${node.id}"`);
  } else {
    seenIds.add(node.id);
  }

  const schema = propSchemas[node.type];
  const parsedProps = schema.safeParse(node.props);
  if (!parsedProps.success) {
    for (const issue of parsedProps.error.issues) {
      errors.push(`Node "${node.id}" (${node.type}): ${issue.path.join('.') || 'props'} ${issue.message}`);
    }
  }

  for (const child of node.children ?? []) {
    validateNodeTree(child, depth + 1, seenIds, counter, errors);
  }
}

export function validateGeneratedUI(raw: unknown): ValidationResult {
  const top = GeneratedUISchema.safeParse(raw);
  if (!top.success) {
    return {
      valid: false,
      errors: top.error.issues.map((i) => `${i.path.join('.') || 'root'}: ${i.message}`),
    };
  }

  const errors: string[] = [];
  const doc = top.data as GeneratedUI;
  validateNodeTree(doc.layout, 1, new Set<string>(), { count: 0 }, errors);

  return errors.length === 0 ? { valid: true, data: doc, errors: [] } : { valid: false, errors };
}
