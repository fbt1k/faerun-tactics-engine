package io.github.fbt1k.faeruntactics.domain.model;
/**
 * ActionEconomy 
 * main action, bonus action, reaction, remaining movement
 */
public final class ActionEconomy {
    protected  boolean  mainAction;
    protected  boolean  bonusAction;
    protected boolean reaction;
    private int remainingMovement;

    public ActionEconomy(int speed) {
        resetForNewTurn(speed);
    }
    public void resetForNewTurn(int speed) {
        this.mainAction = true;
        this.bonusAction = true;
        this.reaction = true;
        this.remainingMovement = speed;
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

    public int  getRemainingMovement() {
        return remainingMovement;
    }

    public boolean consumeRemainingMovement(int cells){
        if(cells > remainingMovement || cells < 0) return false;
        remainingMovement -= cells;
        return true;
    }

    public void addMovement(int cells){
        if(cells > 0) {
            this.remainingMovement += cells;
        }
        
    }
    
    public boolean hasReaction(){
        return reaction;
    }

    public boolean hasBonusAction(){
        return bonusAction;
    }
    
    public boolean hasMainAction(){
        return mainAction;
    }
}