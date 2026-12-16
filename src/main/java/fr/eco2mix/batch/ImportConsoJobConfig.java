package fr.eco2mix.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.namedparam.SimplePropertySqlParameterSource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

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
                            FlatFileItemReader<RawLine> lecteurCsv,
                            JdbcBatchItemWriter<ConsoRegionaleType> ecrivainConso) {
        return new StepBuilder("etapeImport", jobRepository)
                .<RawLine, ConsoRegionaleType>chunk(1000)
                .transactionManager(transactionManager)
                .reader(lecteurCsv)
                .processor(new ConversionProcessor())
                .writer(ecrivainConso)
                .build();
    }

    @Bean
    public Job importConso(JobRepository jobRepository, Step etapeImport) {
        return new JobBuilder("importConso", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(etapeImport)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<ConsoRegionaleType> ecrivainConso(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<ConsoRegionaleType>()
                .dataSource(dataSource)
                .sql("""
                    INSERT INTO conso_regionale
                        (code_insee, horodatage_utc, nature, consommation, thermique, nucleaire,
                         eolien, solaire, hydraulique, pompage, bioenergies, ech_physiques)
                    VALUES
                        (:codeInsee, :horodatageUtc, :nature, :consommation, :thermique, :nucleaire,
                         :eolien, :solaire, :hydraulique, :pompage, :bioenergies, :echPhysiques)
                    AS n
                    ON DUPLICATE KEY UPDATE
                        nature = n.nature,
                        consommation = n.consommation,
                        thermique = n.thermique,
                        nucleaire = n.nucleaire,
                        eolien = n.eolien,
                        solaire = n.solaire,
                        hydraulique = n.hydraulique,
                        pompage = n.pompage,
                        bioenergies = n.bioenergies,
                        ech_physiques = n.ech_physiques
                """)
                .itemSqlParameterSourceProvider(SimplePropertySqlParameterSource::new)
                .assertUpdates(false)
                .build();
    }
}
