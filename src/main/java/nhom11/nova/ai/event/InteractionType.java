package nhom11.nova.ai.event;

public enum InteractionType {
    VIEW("views", 1),
    ADD_TO_CART("carts", 3),
    ORDER("orders", 5);

    public final String field;
    public final int weight;
    InteractionType(String f, int w) {
        field = f;
        weight = w;
    }
}