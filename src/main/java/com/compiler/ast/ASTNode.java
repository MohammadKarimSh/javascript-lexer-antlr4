package com.compiler.ast;

import java.util.List;

public abstract class ASTNode {
    public abstract String prettyPrint(String indent);

    protected final String render(String indent, Object... fields) {
        StringBuilder out = new StringBuilder(indent).append(getClass().getSimpleName());
        String next = indent + "  ";
        for (int i = 0; i < fields.length; i += 2) {
            Object value = fields[i + 1];
            out.append('\n').append(next).append(fields[i]).append(':');
            if (value instanceof List<?>) {
                List<?> nodes = (List<?>) value;
                if (nodes.isEmpty()) out.append(" []");
                for (Object child : nodes) {
                    out.append('\n').append(child == null ? next + "  null"
                            : ((ASTNode) child).prettyPrint(next + "  ").stripTrailing());
                }
            } else if (value instanceof ASTNode) {
                out.append(' ').append(((ASTNode) value).prettyPrint(next).strip());
            } else {
                out.append(' ').append(value);
            }
        }
        return out.append('\n').toString();
    }
}
