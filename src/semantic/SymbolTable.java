package semantic;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class SymbolTable {
    // A stack of scopes. Each scope is a map of variable names to their types.
    private Stack<Map<String, String>> scopes;

    public SymbolTable() {
        scopes = new Stack<>();
        enterScope(); // Push the global scope immediately
    }

    // Call this when entering a new class, method, or block { ... }
    public void enterScope() {
        scopes.push(new HashMap<>());
    }

    // Call this when exiting a block
    public void exitScope() {
        if (scopes.size() > 1) {
            scopes.pop();
        } else {
            System.err.println("Error: Cannot pop global scope");
        }
    }

    // Add a variable to the CURRENT scope
    public void put(String name, String type) {
        scopes.peek().put(name, type);
    }

    // Look up a variable starting from the current scope and going outwards
    public String lookup(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            if (scopes.get(i).containsKey(name)) {
                return scopes.get(i).get(name);
            }
        }
        return null; // Not found
    }
}