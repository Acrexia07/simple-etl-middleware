package com.marlonb.simple_middleware.elements;

import com.marlonb.simple_middleware.model.ProcessedData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Objects;

/*
    Transforms data based on the business requirement
 */
@Component
@Slf4j
public class ExcelItemProcessor implements ItemProcessor<ProcessedData, ProcessedData> {

    @Override
    public ProcessedData process(ProcessedData item) throws Exception {

        // Display message on runtime
        log.info("Processed: {} ", item.getMarketShareId());
        return item;
    }
}
