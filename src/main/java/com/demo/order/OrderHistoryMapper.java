package com.demo.order;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderHistoryMapper {

    void insertHistory(OrderHistory history);
}
