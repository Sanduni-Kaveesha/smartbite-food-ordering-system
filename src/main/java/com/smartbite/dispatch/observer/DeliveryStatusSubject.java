package com.smartbite.dispatch.observer;

import com.smartbite.dispatch.entity.Delivery;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DeliveryStatusSubject implements Subject {

    private final List<Observer> observers = new ArrayList<>();
    private Delivery currentDelivery;

    @Override
    public void registerObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        if (currentDelivery != null) {
            for (Observer observer : observers) {
                observer.update(currentDelivery);
            }
        }
    }

    public void setDeliveryStatus(Delivery delivery) {
        this.currentDelivery = delivery;
        notifyObservers();
    }
}
