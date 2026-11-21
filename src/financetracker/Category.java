package financetracker;

public enum Category {
    GROCERIES("Groceries"), 
    EATOUT("Eating Out"), 
    UNIVERSITY("Uni related"), 
    TRANSPORT("Transport"), 
    ENTERTAINMENT("Entertainment"),
    SUBSCRIPTIONS("Subscriptions"), 
    SHOPPING("Shopping"), 
    OTHER("Other");

    private final String title;

    Category(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}