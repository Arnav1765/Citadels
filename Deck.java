package citadels;

import java.util.*;

    /**
     * A generic list of cards representing the deck contents.
     * This can be used for both DistrictCard and CharacterCard decks.
     * @param <T> the type of card stored in the deck (e.g., DistrictCard, CharacterCard)
     */
public class Deck<T>{

    /**
     * The list of cards in the deck.
     */
    private List<T> cards;

    /**
     * Constructs a new deck with the given list of cards.
     * The deck is automatically shuffled upon creation.
     *
     * @param cards the initial list of cards to populate the deck
     */
    public Deck(List<T> cards){
        this.cards = new ArrayList<>(cards);
        shuffle();
    }

    /**
     * Shuffles the deck randomly.
     */
    public void shuffle(){
        Collections.shuffle(cards);
    }
    public List<T> getCards() {
        return cards;
    }

    /**
     * Checks whether the deck is empty.
     *
     * @return true if the deck contains no cards, false otherwise
     */
    public boolean isEmpty(){
        return cards.isEmpty();
    }

    /**
     * Draws the top card from the deck
     * 
     * @return the top card, null if empty
     */
    public T draw(){
        if(isEmpty()){
            return null;
        }
        else{
            return cards.remove(0);
        }
    }

    /**
     * Adds a card to the bottom of the deck.
     *
     * @param card the card to add
     */
    public void addToBottom(T card){
        cards.add(card);
    }

    /**
     * Adds a card to the top of the deck.
     *
     * @param card the card to add
     */
    public void addToTop(T card){
        cards.add(0, card);
    }
}