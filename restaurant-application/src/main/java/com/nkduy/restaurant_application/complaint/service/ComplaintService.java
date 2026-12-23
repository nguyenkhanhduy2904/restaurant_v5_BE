package com.nkduy.restaurant_application.complaint.service;

import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import com.nkduy.restaurant_application.complaint.dto.request.CreateComplaintRequest;
import com.nkduy.restaurant_application.complaint.dto.request.CreateComplaintResultRequest;
import com.nkduy.restaurant_application.complaint.dto.response.CreateComplaintResponse;
import com.nkduy.restaurant_application.complaint.dto.response.CreateComplaintResultResponse;
import com.nkduy.restaurant_application.complaint.entity.Complaint;
import com.nkduy.restaurant_application.complaint.entity.ComplaintEvident;
import com.nkduy.restaurant_application.complaint.entity.ComplaintItem;
import com.nkduy.restaurant_application.complaint.entity.ComplaintResult;
import com.nkduy.restaurant_application.complaint.repository.ComplaintRepository;
import com.nkduy.restaurant_application.order2.entity.Order;
import com.nkduy.restaurant_application.order2.entity.OrderItem;
import com.nkduy.restaurant_application.order2.repository.Order2Repository;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final Order2Repository order2Repository;
    private final UserRepository userRepository;



    @Transactional
    public CreateComplaintResponse createComplaint(String userId, CreateComplaintRequest request) {
        Order order = order2Repository.findById(request.orderId()).orElseThrow(()-> new ApiException(ErrorCode.ORDER_NOT_FOUND));

        if(Instant.now().isAfter(order.getCreatedAt().plus(24, ChronoUnit.HOURS))){
            throw new ApiException(ErrorCode.COMPLAINT_WINDOW_CLOSED);
        }

        if(!order.getUser().getId().equals(userId)){
            throw new ApiException(ErrorCode.ORDER_NOT_FOUND);
        }

        Map<String, OrderItem> orderItemMap = order.getOrderItems().stream().collect(Collectors.toMap(OrderItem::getId, orderItem -> orderItem));

        if(!request.orderItemIds().stream().allMatch(orderItemMap::containsKey)){
            throw new ApiException(ErrorCode.ORDER_ITEM_NOT_FOUND);
        };

        if(orderItemMap.size() != request.orderItemIds().size()){
            throw new ApiException(ErrorCode.ORDER_ITEM_NOT_FOUND);
        }

        Complaint complaint = Complaint.builder()

                .order(order)
                .complaintDescription(request.description())
                .user(order.getUser())



                .build();

        List<ComplaintItem> items = new ArrayList<>();

        for (String itemId : request.orderItemIds()) {
            ComplaintItem complaintItem = ComplaintItem.builder()

                    .orderItem(orderItemMap.get(itemId))
                    .complaint(complaint)
                    .build();

            items.add(complaintItem);

        }

        List<ComplaintEvident> evidents = new ArrayList<>();
        for (String e : request.evidents()){
            ComplaintEvident evident = ComplaintEvident.builder()

                    .complaint(complaint)
                    .objectKey(e)
                    .build();
            evidents.add(evident);
        }

        complaint.setComplaintItems(items);
        complaint.setEvidents(evidents);

        Complaint saved =  complaintRepository.save(complaint);

        return new CreateComplaintResponse(
                saved.getId(),
                saved.getOrder().getId(),
                saved.getStatus()
        );


    }

    @Transactional
    public CreateComplaintResultResponse createComplaintResult(String userId, String id, CreateComplaintResultRequest request) {

        Complaint complaint = complaintRepository.findById(id).orElseThrow(()-> new ApiException(ErrorCode.COMPLAINT_NOT_FOUND));

        User user = userRepository.findById(userId).orElseThrow(()-> new ApiException(ErrorCode.USER_NOT_FOUND));


        ComplaintResult result = ComplaintResult.builder()
                .complaint(complaint)
                .note(request.note())
                .solution(request.solution())
                .amount(request.amount())
                .issuedBy(user)
                .build();

        complaint.setResult(result);

        Complaint saved = complaintRepository.save(complaint);

        return new CreateComplaintResultResponse(
                saved.getResult().getId(),
                saved.getId(),
                saved.getOrder().getId(),
                saved.getUser().getId(),
                saved.getUser().getDisplayName(),
                saved.getResult().getNote(),
                saved.getResult().getSolution(),
                saved.getResult().getAmount()

        );


    }
}
