package esy.graphql;

import com.querydsl.core.types.Path;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;

/**
 * Builds a GraphQL query or mutation document string with inline or variable arguments.
 * Operation and argument names are Strings; payload field names use Querydsl paths when available.
 */
public final class GraphqlBuilder {

    private enum Kind {
        QUERY,
        MUTATION
    }

    private final Kind kind;
    private final String operation;
    private @Nullable String operationName;
    private final Map<String, Object> allArgument = new LinkedHashMap<>();
    private final PayloadBuilder payload = new PayloadBuilder();

    private GraphqlBuilder(final Kind kind, final String operation) {
        this.kind = kind;
        this.operation = operation;
    }

    public static GraphqlBuilder query(final String operation) {
        return new GraphqlBuilder(Kind.QUERY, operation);
    }

    public static GraphqlBuilder mutation(final String operation) {
        return new GraphqlBuilder(Kind.MUTATION, operation);
    }

    public GraphqlBuilder operationName(final String name) {
        this.operationName = name;
        return this;
    }

    public GraphqlBuilder setVariableArgument(final String name, final String type) {
        return setArgument(name, new VariableReference(name, type));
    }

    public GraphqlBuilder setArgument(final String name, final @Nullable Object value) {
        this.allArgument.put(name, value);
        return this;
    }

    public GraphqlBuilder setArgument(final String name, final Consumer<InputBuilder> nested) {
        final var input = new InputBuilder();
        nested.accept(input);
        return setArgument(name, input);
    }

    public GraphqlBuilder addField(final Path<?> path) {
        this.payload.addField(path);
        return this;
    }

    public GraphqlBuilder addField(final String name) {
        this.payload.addField(name);
        return this;
    }

    public GraphqlBuilder addField(final Path<?> path, final Consumer<PayloadBuilder> nested) {
        this.payload.addField(path, nested);
        return this;
    }

    public GraphqlBuilder addField(final String name, final Consumer<PayloadBuilder> nested) {
        this.payload.addField(name, nested);
        return this;
    }

    public String writeJson() {
        final var document = new StringBuilder();
        final var allVariable = this.allArgument.values().stream()
                .filter(VariableReference.class::isInstance)
                .map(VariableReference.class::cast)
                .toList();
        if (this.kind == Kind.MUTATION || this.operationName != null || !allVariable.isEmpty()) {
            document.append(this.kind == Kind.MUTATION ? "mutation" : "query");
            if (this.operationName != null) {
                document.append(' ').append(this.operationName);
            }
            if (!allVariable.isEmpty()) {
                document.append('(');
                for (var index = 0; index < allVariable.size(); index++) {
                    if (index > 0) {
                        document.append(", ");
                    }
                    final var variable = allVariable.get(index);
                    document.append('$').append(variable.name()).append(": ").append(variable.type());
                }
                document.append(')');
            }
            document.append(" { ");
            writeOperation(document);
            document.append(" }");
        } else {
            document.append('{');
            writeOperation(document);
            document.append('}');
        }
        return document.toString();
    }

    private void writeOperation(final StringBuilder document) {
        document.append(this.operation);
        if (!this.allArgument.isEmpty()) {
            document.append('(');
            var first = true;
            for (final var entry : this.allArgument.entrySet()) {
                if (!first) {
                    document.append(", ");
                }
                first = false;
                document.append(entry.getKey()).append(": ");
                writeValue(document, entry.getValue());
            }
            document.append(')');
        }
        if (!this.payload.isEmpty()) {
            document.append(" { ");
            this.payload.writeTo(document);
            document.append(" }");
        }
    }

    static void writeValue(final StringBuilder document, final @Nullable Object value) {
        if (value == null) {
            document.append("null");
            return;
        }
        if (value instanceof VariableReference variable) {
            document.append('$').append(variable.name());
            return;
        }
        if (value instanceof InputBuilder input) {
            writeObject(document, input.toMap());
            return;
        }
        if (value instanceof Map<?, ?> map) {
            writeObject(document, map);
            return;
        }
        if (value instanceof List<?> list) {
            writeList(document, list);
            return;
        }
        if (value instanceof Boolean || value instanceof Number) {
            document.append(value);
            return;
        }
        if (value instanceof Enum<?> enumeration) {
            document.append(enumeration.name());
            return;
        }
        if (value instanceof UUID uuid) {
            document.append('"').append(uuid).append('"');
            return;
        }
        document.append('"').append(escape(String.valueOf(value))).append('"');
    }

    private static void writeObject(final StringBuilder document, final Map<?, ?> map) {
        document.append('{');
        var first = true;
        for (final var entry : map.entrySet()) {
            if (!first) {
                document.append(", ");
            }
            first = false;
            document.append(entry.getKey()).append(": ");
            writeValue(document, entry.getValue());
        }
        document.append('}');
    }

    private static void writeList(final StringBuilder document, final List<?> list) {
        document.append('[');
        for (var index = 0; index < list.size(); index++) {
            if (index > 0) {
                document.append(", ");
            }
            writeValue(document, list.get(index));
        }
        document.append(']');
    }

    private static String escape(final String value) {
        final var escaped = new StringBuilder(value.length() + 8);
        for (var index = 0; index < value.length(); index++) {
            final var character = value.charAt(index);
            switch (character) {
                case '\\' -> escaped.append("\\\\");
                case '"' -> escaped.append("\\\"");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> escaped.append(character);
            }
        }
        return escaped.toString();
    }

    private record VariableReference(String name, String type) {
    }

    /**
     * Builds a GraphQL input object with String keys (no Q-paths).
     */
    public static final class InputBuilder {

        private final Map<String, Object> allField = new LinkedHashMap<>();

        InputBuilder() {
        }

        public InputBuilder setValue(final String name, final @Nullable Object value) {
            this.allField.put(name, value);
            return this;
        }

        public InputBuilder setObject(final String name, final Consumer<InputBuilder> nested) {
            final var input = new InputBuilder();
            nested.accept(input);
            return setValue(name, input);
        }

        public InputBuilder setArray(final String name, final Consumer<ArrayBuilder> nested) {
            final var array = new ArrayBuilder();
            nested.accept(array);
            return setValue(name, array.toList());
        }

        Map<String, Object> toMap() {
            return Collections.unmodifiableMap(this.allField);
        }
    }

    /**
     * Builds a GraphQL array value for {@link InputBuilder#setArray}.
     */
    public static final class ArrayBuilder {

        private final List<Object> allElement = new ArrayList<>();

        ArrayBuilder() {
        }

        public ArrayBuilder add(final String value) {
            this.allElement.add(value);
            return this;
        }

        public ArrayBuilder add(final Consumer<InputBuilder> nested) {
            final var input = new InputBuilder();
            nested.accept(input);
            this.allElement.add(input);
            return this;
        }

        List<Object> toList() {
            return List.copyOf(this.allElement);
        }
    }

    /**
     * Builds a GraphQL response payload selection set.
     */
    public static final class PayloadBuilder {

        private final List<Field> allField = new ArrayList<>();

        PayloadBuilder() {
        }

        public PayloadBuilder addField(final Path<?> path) {
            return addField(path.getMetadata().getName());
        }

        public PayloadBuilder addField(final String name) {
            this.allField.add(new Field(name, null));
            return this;
        }

        public PayloadBuilder addField(final Path<?> path, final Consumer<PayloadBuilder> nested) {
            return addField(path.getMetadata().getName(), nested);
        }

        public PayloadBuilder addField(final String name, final Consumer<PayloadBuilder> nested) {
            final var payload = new PayloadBuilder();
            nested.accept(payload);
            this.allField.add(new Field(name, payload));
            return this;
        }

        boolean isEmpty() {
            return this.allField.isEmpty();
        }

        void writeTo(final StringBuilder document) {
            for (var index = 0; index < this.allField.size(); index++) {
                if (index > 0) {
                    document.append(' ');
                }
                final var field = this.allField.get(index);
                document.append(field.name());
                final var nested = field.nested();
                if (nested != null && !nested.isEmpty()) {
                    document.append(" { ");
                    nested.writeTo(document);
                    document.append(" }");
                }
            }
        }

        private record Field(String name, @Nullable PayloadBuilder nested) {
        }
    }
}
