package logic.player;

public enum PlayerAction {

    NULL(1),

    ARROW_UP(1),
    ARROW_DOWN(1),
    ARROW_LEFT(1),
    ARROW_RIGHT(1),

    SURPRISED(3),
    SUCCESS(3),
    FAIL(3),

    LOCK(1),

    INTERACTABLE(1);

    final int priority;
    PlayerAction(int priority) { this.priority = priority; }

}
