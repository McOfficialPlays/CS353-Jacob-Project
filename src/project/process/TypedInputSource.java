package project.process;

import java.util.List;

public class TypedInputSource implements InputSource {

    private final List<Integer> values;

    public TypedInputSource(List<Integer> values) {
        this.values = List.copyOf(values);
    }

    public List<Integer> getValues() {
        return values;
    }

    @Override
    public String getIdentifier() {
        return "Typed Input";
    }
}