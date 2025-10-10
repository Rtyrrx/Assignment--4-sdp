package net.madias.mcds;

import java.util.ArrayList;
import java.util.List;

public class Bridge {
    private final List<ChatAdapter> adapters = new ArrayList<>();

    public void addAdapter(ChatAdapter adapter) {
        adapter.onMessageReceived(message -> {
            for (ChatAdapter target : adapters) {
                if (target != adapter) {
                    target.sendMessage(message);
                }
            }
        });
        adapters.add(adapter);
    }

    public int getAdapterCount() {
        return adapters.size();
    }
}
