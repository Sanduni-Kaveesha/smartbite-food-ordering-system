package com.smartbite.dispatch.observer;

import com.smartbite.dispatch.entity.Delivery;

public interface Observer {
    void update(Delivery delivery);
}
