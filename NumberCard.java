public class NumberCard extends Card 
{
    private final int number;

    public NumberCard(String color, int number) 
    {
        super(color);
        this.number = number;
    }

    public int getNumber() 
    {return number;}


    public String getLabel() 
    {return String.valueOf(number);}

    public boolean canPlayOn(Card topCard, String activeColor) 
    {
        if (getColor().equals(activeColor)) 
        {return true;}

        if (topCard instanceof NumberCard) 
        {
            NumberCard other = (NumberCard) topCard;
            return this.number == other.number;
        }
        return false;
    }
}
