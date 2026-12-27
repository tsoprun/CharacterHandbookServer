package hr.algebra.dnd5e.server.service;


import hr.algebra.dnd5e.server.dto.campaign.CampaignEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;


@Service
@RequiredArgsConstructor
public class CampaignEventService {
    private static final long TIMEOUT = 30 * 60 * 1000L;

    private final CampaignAccessService campaignAccessService;
    private final Map<Integer, List<SseEmitter>>emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Integer accountId, Integer campaignId){
        campaignAccessService.findWithAccess(campaignId, accountId);

        SseEmitter emitter = new SseEmitter(TIMEOUT);
        emitters.computeIfAbsent(campaignId, id -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> remove(campaignId, emitter));
        emitter.onTimeout(() -> remove(campaignId, emitter));
        emitter.onError(t -> remove(campaignId, emitter));

        try{
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            remove (campaignId, emitter);
        }
        return emitter;
    }

    public void send(Integer campaignId, CampaignEvent event){
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendNow(campaignId, event);
                }
            });
        } else {
            sendNow(campaignId, event);
        }
    }

    public void sendNow(Integer campaignId, CampaignEvent event){
        for (SseEmitter emitter : emitters.getOrDefault(campaignId, List.of())) {
            try{
                emitter.send(SseEmitter.event().name(event.type()).data(event));
            }catch (IOException e){
                remove(campaignId, emitter);
            }
        }
    }


    private void remove(Integer campaignId, SseEmitter emitter) {
        List <SseEmitter> list = emitters.get(campaignId);
        if(list != null){
            list.remove(emitter);
        }
    }
}
