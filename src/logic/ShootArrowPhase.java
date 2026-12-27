package logic;

public class ShootArrowPhase extends TurnPhase {

    public ShootArrowPhase() {
        super(new ArrowValidator());
    }

    @Override
    public String getName() {
        return "SHOOT_ARROW";
    }

    @Override
    public String getInstruction() {
        return "Select a target for the arrow";
    }

    @Override
    public TurnPhase nextPhase() {
        return new MoveAmazonPhase();
    }
}