package com.example.demo.inventory.factory;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class InventoryHandlerFactory {
    
    private final Map<String, InventoryHandler> handlers = new HashMap<>();
    
    public InventoryHandlerFactory(List<InventoryHandler> handlerList) {
        for (InventoryHandler handler : handlerList) {
            handlers.put(handler.getHandlerType(), handler);
        }
    }
    
    public InventoryHandler getHandler(String type) {
        InventoryHandler handler = handlers.get(type);
        if (handler == null) {
            throw new IllegalArgumentException("Unknown handler type: " + type);
        }
        return handler;
    }
    
    public InventoryHandler getDefaultHandler() {
        return getHandler("FIFO");
    }
}
