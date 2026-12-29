package pro.mir0n.esquire.enyMan.messaging;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import pro.mir0n.esquire.common.EsqConstants;
import pro.mir0n.esquire.enyMan.queue.CreateReconcileItem;
import pro.mir0n.messaging.BusConstants;
import pro.mir0n.messaging.IXRod;
import pro.mir0n.messaging.MessagingBus;
import pro.mir0n.messaging.RodEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntityBusAdapterTest {

    @Test
    @DisplayName("a peer's create goes to the move queue, a new shortcut does not")
    void peerCreate() {
        IXRod rod = mock(IXRod.class);
        MessagingBus bus = mock(MessagingBus.class);
        when(bus.getXRod(EsqConstants.BUS_KEY_ENTITY)).thenReturn(rod);
        EntityBusAdapter adapter;
        try (MockedStatic<MessagingBus> messagingBus = mockStatic(MessagingBus.class)) {
            messagingBus.when(MessagingBus::getInstance).thenReturn(bus);
            adapter = new EntityBusAdapter();
        }
        List<CreateReconcileItem> items = new ArrayList<>();
        adapter.onPeerCreate(items::add);
        ArgumentCaptor<Consumer<RodEvent>> worker = ArgumentCaptor.captor();
        verify(rod).setWorker(anyString(), worker.capture());

        worker.getValue().accept(created(35, "20~7"));
        assertThat(items).isEmpty();

        worker.getValue().accept(created(34, "7"));
        assertThat(items).hasSize(1);
        assertThat(items.get(0).entityId()).isEqualTo("7");
    }

    private static RodEvent created(int kind, String id) {
        return new RodEvent(RodEvent.Op.CREATE, kind, id, null, null, System.currentTimeMillis(), "cid", "rid", null, null,
                BusConstants.MSG_TYPE_ENTITY_BROADCASTS, Map.of(EsqConstants.TEXT_PARENT_ID, "20"));
    }
}
