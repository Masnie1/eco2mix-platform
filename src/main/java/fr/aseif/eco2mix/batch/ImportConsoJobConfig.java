package fr.aseif.eco2mix.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ImportConsoJobConfig {

    private static final Logger log = LoggerFactory.getLogger(ImportConsoJobConfig.class);

    @Bean
    public FlatFileItemReader<RawLine> lecteurCsv(@Value("${eco2mix.fichier}") String fichier) {
        return new FlatFileItemReaderBuilder<RawLine>()
                .name("lecteurCsv")
                .resource(new FileSystemResource(fichier))
                .encoding("UTF-8")
                .linesToSkip(1)
                .lineMapper(new LigneBruteLineMapper())
                .maxItemCount(20_000) // temporaire pour tester vite
                .build();
    }

    @Bean
    public Step etapeImport(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            FlatFileItemReader<RawLine> lecteurCsv) {
        return new StepBuilder("etapeImport", jobRepository)
                .<RawLine, RawLine>chunk(1000) // Par étape de 1000 ligne
                .transactionManager(transactionManager)
                .reader(lecteurCsv)
                .writer(chunk -> log.info("Chunk de {} lignes, de la ligne {} à {}",
                        chunk.size(),
                        chunk.getItems().getFirst().numeroLigne(),
                        chunk.getItems().getLast().numeroLigne()))
                .build();
    }

    @Bean
    public Job importConso(JobRepository jobRepository, Step etapeImport) {
        return new JobBuilder("importConso", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(etapeImport)
                .build();
    }
}
