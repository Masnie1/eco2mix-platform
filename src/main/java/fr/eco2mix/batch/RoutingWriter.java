package fr.eco2mix.batch;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.ArrayList;
import java.util.List;

public class RoutingWriter implements ItemWriter<LineResult> {

    private final ItemWriter<RegionalConsumption> consumptionWriter;
    private final ItemWriter<LineResult.Rejected> rejectedLineWriter;

    public RoutingWriter(ItemWriter<RegionalConsumption> consumptionWriter,
                         ItemWriter<LineResult.Rejected> rejectedLineWriter) {
        this.consumptionWriter = consumptionWriter;
        this.rejectedLineWriter = rejectedLineWriter;
    }

    @Override
    public void write(Chunk<? extends LineResult> chunk) throws Exception {
        List<RegionalConsumption> validLines = new ArrayList<>();
        List<LineResult.Rejected> rejectedLines = new ArrayList<>();

        // Chaque ligne part vers la table qui lui correspond
        for (LineResult result : chunk) {
            switch (result) {
                case LineResult.Valid valid -> validLines.add(valid.consumption());
                case LineResult.Rejected rejected -> rejectedLines.add(rejected);
            }
        }

        if (!validLines.isEmpty()) consumptionWriter.write(new Chunk<>(validLines));
        if (!rejectedLines.isEmpty()) rejectedLineWriter.write(new Chunk<>(rejectedLines));
    }
}