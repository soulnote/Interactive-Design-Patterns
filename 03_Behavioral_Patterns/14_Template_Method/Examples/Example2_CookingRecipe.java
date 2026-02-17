/**
 * Example 2: Cooking Recipe Template
 */

abstract class Recipe {
    void prepare() {
        gatherIngredients();
        cook();
        serve();
    }
    abstract void gatherIngredients();
    abstract void cook();
    void serve() { System.out.println("Serving dish..."); }
}

class PastaRecipe extends Recipe {
    public void gatherIngredients() { System.out.println("Gathering pasta, sauce..."); }
    public void cook() { System.out.println("Cooking pasta..."); }
}

public class Example2_CookingRecipe {
    public static void main(String[] args) {
        new PastaRecipe().prepare();
    }
}
