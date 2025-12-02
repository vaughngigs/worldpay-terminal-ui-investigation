package com.vantiv.sampleapp;


/**
 * Represents a line item in a scrollable list.
 * This class encapsulates the details of an item, including its name and amount.
 */
public class ScrollLineItem
{
    private String itemName;
    private String itemAmount;

    public ScrollLineItem(String itemName, String itemAmount)
    {
        this.itemName = itemName;
        this.itemAmount = itemAmount;
    }

    public String getItemName()
    {
        return itemName;
    }

    public String getItemAmount()
    {
        return itemAmount;
    }

    @Override
    public String toString()
    {
        return "ScrollLineItem{" +
                "itemName='" + itemName + '\'' +
                ", itemAmount='" + itemAmount + '\'' +
                '}';
    }
}
