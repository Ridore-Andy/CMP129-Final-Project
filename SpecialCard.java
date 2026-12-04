public class SpecialCard extends Card 
{
    private final String action; // SKIP, REVERSE, DRAW_TWO, WILD, WILD_DRAW_FOUR

    public SpecialCard(String color, String action) 
    {
        super(isWildAction(action) ? "WILD" : color);
        this.action = action;
    }

    public String getAction() 
    {return action;}

    public static boolean isWildAction(String action) 
    {return "WILD".equals(action) || "WILD_DRAW_FOUR".equals(action);}

    public String getLabel() 
    {return action;}

    public boolean canPlayOn(Card topCard, String activeColor) 
    {
        if (isWildAction(action) || getColor().equals(activeColor)) 
        {return true;}

        if (topCard instanceof SpecialCard) 
        {
            SpecialCard other = (SpecialCard) topCard;
            return this.action.equals(other.action);
        }
        return false;
    }
}
