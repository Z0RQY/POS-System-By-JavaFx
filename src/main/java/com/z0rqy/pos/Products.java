package com.z0rqy.pos;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Products {

    private SimpleStringProperty code;
    private SimpleStringProperty name;
    private SimpleDoubleProperty price;
    private SimpleIntegerProperty count;

    public Products(String code, String name, double price, int count){
        this.code = new SimpleStringProperty(code);
        this.name = new SimpleStringProperty(name);
        this.price = new SimpleDoubleProperty(price);
        this.count = new SimpleIntegerProperty(count);
    }
    public SimpleStringProperty getSimplePropertyCode(){
        return code;
    }
    public SimpleStringProperty getSimplePropertyName(){
        return name;
    }
    public SimpleDoubleProperty getSimplePropertyPrice(){
        return price;
    }
    public SimpleIntegerProperty getSimplePropertyCount(){
        return count;
    }
    public void setCode(String newCode) {
        this.code.set(newCode);
    }
    public void setName(String newName) {
        this.name.set(newName);
    }
    public void setPrice(double newPrice) {
        this.price.set(newPrice);
    }
    public void setCount(int newCount) {
        this.count.set(newCount);
    }
}