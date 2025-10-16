package com.marlonb.simple_middleware.elements;

import com.marlonb.simple_middleware.model.ProcessedData;
import com.marlonb.simple_middleware.repository.ProcessedDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ExcelItemWriter implements ItemWriter<ProcessedData> {

    private final ProcessedDataRepository dataRepository;

    @Override
    public void write(Chunk<? extends ProcessedData> chunk) throws Exception {

        // Process: Retrieve all processed data by chunk and store it to the database
        List<? extends ProcessedData> items = chunk.getItems();
        dataRepository.saveAll(items);
        log.info("Saved {} records to database", items.size());
    }
}
