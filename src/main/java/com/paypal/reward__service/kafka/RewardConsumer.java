package com.paypal.reward__service.kafka;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paypal.reward__service.entity.Reward;
import com.paypal.reward__service.entity.Transaction;
import com.paypal.reward__service.repository.RewardRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class RewardConsumer {
    private final RewardRepository rewardRepository;
    private final ObjectMapper mapper;

    public RewardConsumer(RewardRepository rewardRepository, ObjectMapper mapper) {
        this.rewardRepository = rewardRepository;
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    @KafkaListener(topics = "txn-initiated" , groupId = "reward-group")
    public void consumerTransaction(Transaction transaction){
        try{
            if(rewardRepository.existsByTransactionId(transaction.getId())){
                // means we already given reward for this transaction so return ;
                System.out.println("reward is already given earler ffor this transaction");
                return;
            }
            // then proccess a reward for this transaction
            Reward reward=new Reward(); // making a new reward for this
            reward.setUserId(transaction.getSenderId());
            reward.setPoints(transaction.getAmount()*10);
            reward.setSentAt(LocalDateTime.now());
            reward.setTransactionId(transaction.getId());
            rewardRepository.save(reward);// saving the reward
            System.out.println("reward saved"+reward);
        }
        catch (Exception e){
            System.out.println(e.getMessage());
            throw e;// spring kafka will take care the retry process

        }

    }
}
