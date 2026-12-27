package logic;

public class MoveAmazonPhase extends TurnPhase {

    public MoveAmazonPhase() {
        super(new MovementValidator());
    }

    @Override
    public String getName() {
        return "MOVE_AMAZON";
    }

    @Override
    public String getInstruction() {
        return "Select and move an Amazon";
    }

    @Override
    public TurnPhase nextPhase() {
        return new ShootArrowPhase();
    }
}