package ugr.research.util;

public class Move {
    public enum MoveType {
        RECONSIDERATION,
        MIGRATION;
    }

    private MoveType moveType;
    private int from;
    private int to;

    public Move(MoveType moveType, int from, int to) {
        this.moveType = moveType;
        this.from = from;
        this.to = to;
    }

    public MoveType getMoveType() {
        return moveType;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }
    
    public void setMoveType(MoveType moveType) {
        this.moveType = moveType;
    }

    public void setFrom(int from) {
        this.from = from;
    }

    public void setTo(int to) {
        this.to = to;
    }

    @Override
    public String toString() {
        return "Move [moveType=" + moveType + ", from=" + from + ", to=" + to + "]";
    }
}
