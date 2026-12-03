package io.github.fbt1k.faeruntactics.domain.model;
/**
 * ActionEconomy 
 * main action, bonus action, reaction, remaining movement
 */
public class ActionEconomy {
    protected  boolean  mainAction;
    protected  boolean  bonusAction;
    protected boolean reaction;
    private int remainingMovement;


    public ActionEconomy(int mainAction, int bonusAction, int reaction, int remainingMovement) {
        this.mainAction = true;
        this.bonusAction = true;
        this.reaction = true;
        this.remainingMovement = MaxSpeed;
    }

    public boolean isMainAction() {
        return mainAction;
    }
    public boolean consumeMainAction() {
        if (!mainAction) return false;
        mainAction = false;
        return true;
    }
    public boolean isBonusAction() {
        return bonusAction;
    }
    public boolean consumeBonusAction() {
        if (!bonusAction) return false;
        bonusAction = false;
        return true;
    }
    public boolean isReaction() {
        return reaction;
    }

    public boolean consumeReaction() {
        if (!reaction) return false;
        reaction = false;
        return true;
    }

    public boolean getRemainingMovement() {
        return remainingMovement;
    }

    public boolean consumeRemainingMovment(int cells){
        if(cells > remainingMovement || cells < 0) return false;
        remainingMovement -= cells;
        return true;
    }

    public void addMovement(int cells){
        if(cells > 0) {
            this.remainingMovement += cells;
        }
        
    }
}