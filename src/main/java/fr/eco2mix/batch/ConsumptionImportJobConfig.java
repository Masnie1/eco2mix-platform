package fr.eco2mix.batch;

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
public class ConsumptionImportJobConfig {

    @Bean
    public FlatFileItemReader<RawLine> csvReader(@Value("${eco2mix.file}") String file) {
        return new FlatFileItemReaderBuilder<RawLine>()
                .name("csvReader")
                .resource(new FileSystemResource(file))
                .encoding("UTF-8")
                .linesToSkip(1)
                .lineMapper(new RawLineMapper())
                .maxItemCount(20_000) // temporaire pour tester vite
                .build();
    }

    @Bean
    public Step importStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           FlatFileItemReader<RawLine> csvReader,
                           JdbcBatchItemWriter<RegionalConsumption> consumptionWriter) {
        return new StepBuilder("importStep", jobRepository)
                .<RawLine, RegionalConsumption>chunk(1000)
                .transactionManager(transactionManager)
                .reader(csvReader)
                .processor(new ConversionProcessor())
                .writer(consumptionWriter)
                .build();
    }

    @Bean
    public Job consumptionImportJob(JobRepository jobRepository, Step importStep) {
        return new JobBuilder("consumptionImportJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(importStep)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<RegionalConsumption> consumptionWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<RegionalConsumption>()
                .dataSource(dataSource)
                .sql("""
                    INSERT INTO regional_consumption
                        (insee_code, measured_at_utc, data_status, consumption, thermal, nuclear,
                         wind, solar, hydro, pumping, bioenergy, physical_exchanges)
                    VALUES
                        (:inseeCode, :measuredAtUtc, :dataStatus, :consumption, :thermal, :nuclear,
                         :wind, :solar, :hydro, :pumping, :bioenergy, :physicalExchanges)
                    AS n
                    ON DUPLICATE KEY UPDATE
                        data_status = n.data_status,
                        consumption = n.consumption,
                        thermal = n.thermal,
                        nuclear = n.nuclear,
                        wind = n.wind,
                        solar = n.solar,
                        hydro = n.hydro,
                        pumping = n.pumping,
                        bioenergy = n.bioenergy,
                        physical_exchanges = n.physical_exchanges
                """)
                .itemSqlParameterSourceProvider(SimplePropertySqlParameterSource::new)
                .assertUpdates(false)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<LineResult.Rejected> rejectedLineWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<LineResult.Rejected>()
                .dataSource(dataSource)
                .sql("""
                    INSERT INTO rejected_line (line_number, raw_content, reason, field_name)
                    VALUES (:lineNumber, :rawContent, :reason, :fieldName)
                """)
                .itemSqlParameterSourceProvider(SimplePropertySqlParameterSource::new)
                .build();
    }
}