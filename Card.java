public abstract class Card 
{
    private final String color;

    public Card(String color) 
    {this.color = color;}

    public String getColor() 
    {return color;}

    public abstract String getLabel();

    public abstract boolean canPlayOn(Card topCard, String activeColor);


    public String toString() 
    {return color + " " + getLabel();}
}

