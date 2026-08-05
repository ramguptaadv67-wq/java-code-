package com.backtest.platform.dataprovider;

import com.backtest.platform.config.AppProperties;
import com.backtest.platform.domain.common.Timeframe;
import com.backtest.platform.domain.market.Candle;
import com.backtest.platform.domain.market.CandleSeries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Alpha Vantage historical-data provider. Requires an API key configured via
 * {@code ALPHA_VANTAGE_API_KEY}.
 */
@Component
public class AlphaVantageProvider implements HistoricalDataProvider {

    private static final Logger log = LoggerFactory.getLogger(AlphaVantageProvider.class);
    private static final String TIME_SERIES_FUNC = "TIME_SERIES_DAILY";
    private static final String INTRADAY_FUNC = "TIME_SERIES_INTRADAY";

    private final AppProperties.Provider props;
    private final RestTemplate restTemplate;

    public AlphaVantageProvider(AppProperties appProperties, RestTemplate restTemplate) {
        this.props = appProperties.dataProviders().alphaVantage();
        this.restTemplate = restTemplate;
    }

    @Override
    public String id() { return "alpha-vantage"; }

    @Override
    public String displayName() { return "Alpha Vantage"; }

    @Override
    public boolean isConfigured() {
        return props != null && props.apiKey() != null && !props.apiKey().isBlank();
    }

    @Override
    public boolean supports(String market, String symbol) {
        return isConfigured() && symbol != null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public CandleSeries fetch(String symbol, Timeframe timeframe, Instant from, Instant to) {
        if (!isConfigured()) {
            throw new IllegalStateException("Alpha Vantage API key not configured");
        }
        String interval = mapInterval(timeframe);
        String url = String.format("%s/query?function=%s&symbol=%s&interval=%s&outputsize=full&apikey=%s",
                props.baseUrl(), interval != null ? INTRADAY_FUNC : TIME_SERIES_FUNC,
                symbol, interval != null ? interval : "60min", props.apiKey());

        log.debug("Fetching {} {} from Alpha Vantage", symbol, timeframe.getLabel());
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        if (response == null) return new CandleSeries(symbol, timeframe, from, to, List.of());

        // Parse response — find the time series key
        String seriesKey = response.keySet().stream()
                .filter(k -> k.contains("Time Series"))
                .findFirst().orElse(null);
        if (seriesKey == null) return new CandleSeries(symbol, timeframe, from, to, List.of());

        Map<String, Map<String, String>> series = (Map<String, Map<String, String>>) response.get(seriesKey);
        if (series == null) return new CandleSeries(symbol, timeframe, from, to, List.of());

        List<Candle> candles = new ArrayList<>();
        for (var entry : series.entrySet()) {
            try {
                Instant ts = parseTimestamp(entry.getKey(), timeframe);
                if (ts.isBefore(from) || ts.isAfter(to)) continue;
                Map<String, String> ohlc = entry.getValue();
                candles.add(new Candle(
                        ts,
                        Double.parseDouble(ohlc.get("1. open")),
                        Double.parseDouble(ohlc.get("2. high")),
                        Double.parseDouble(ohlc.get("3. low")),
                        Double.parseDouble(ohlc.get("4. close")),
                        Double.parseDouble(ohlc.getOrDefault("5. volume", "0"))
                ));
            } catch (Exception ignored) {}
        }
        candles.sort((a, b) -> a.timestamp().compareTo(b.timestamp()));
        return new CandleSeries(symbol, timeframe, from, to, candles);
    }

    private String mapInterval(Timeframe tf) {
        return switch (tf) {
            case M1, M5, M10, M15, M30 -> null; // Alpha Vantage supports 1,5,15,30 min
            case H1 -> "60min";
            default -> null; // daily
        };
    }

    @SuppressWarnings("unchecked")
    private Instant parseTimestamp(String key, Timeframe tf) {
        try {
            if (tf == Timeframe.D1 || tf == Timeframe.W1 || tf == Timeframe.MO) {
                return LocalDate.parse(key).atStartOfDay(ZoneId.of("UTC")).toInstant();
            }
            // "2024-01-15 14:30:00"
            return java.time.LocalDateTime.parse(key.replace(" ", "T"))
                    .atZone(java.time.ZoneId.of("America/New_York"))
                    .toInstant();
        } catch (Exception e) {
            return Instant.parse(key);
        }
    }
}
