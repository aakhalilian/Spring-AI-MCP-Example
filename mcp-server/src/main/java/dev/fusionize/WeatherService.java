package dev.fusionize;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WeatherService {
    public record WeatherData(int tempCelsius, String condition, int humidity, String recommendedItems) {}
    public record WeatherInfo(String city, int temperature, String unit, String condition, int humidity, String recommendedItems) {}

    public record TravelData(String bestTime, List<String> mustSee, List<String> mustTry, String tips) {}
    public record TravelTips(String destination, String bestTime, List<String> mustSee, List<String> mustTry, String tips) {}

    public record UmbrellaRecommendation(String city, boolean recommend, String reason, String weatherCondition) {}
    public record WeatherComparison(WeatherInfo city1, WeatherInfo city2, String comparison) {}

    @Tool(name = "getWeather", description = "Get current weather information for a city")
    public WeatherInfo getWeather(
            String city,
            String units) {

        // Simulated weather database
        Map<String, WeatherData> weatherDb = Map.of(
                "paris", new WeatherData(15, "Rainy", 80, "umbrella"),
                "tokyo", new WeatherData(22, "Sunny", 60, "sunglasses"),
                "new york", new WeatherData(18, "Cloudy", 70, "light jacket"),
                "london", new WeatherData(12, "Foggy", 85, "umbrella and jacket"),
                "sydney", new WeatherData(25, "Sunny", 55, "sunscreen"),
                "dubai", new WeatherData(35, "Hot and sunny", 40, "hat and water"),
                "amsterdam", new WeatherData(14, "Rainy", 75, "raincoat"),
                "singapore", new WeatherData(30, "Hot and humid", 85, "light clothes"),
                "mumbai", new WeatherData(32, "Hot", 70, "sunscreen and water"),
                "berlin", new WeatherData(10, "Cold and cloudy", 65, "warm jacket")
        );

        WeatherData data = weatherDb.getOrDefault(
                city.toLowerCase(),
                new WeatherData(20, "Unknown", 50, "standard travel items")
        );

        int temperature = data.tempCelsius;
        String unit = "°C";

        if ("fahrenheit".equalsIgnoreCase(units)) {
            temperature = (int) (temperature * 9.0 / 5.0 + 32);
            unit = "°F";
        }

        return new WeatherInfo(
                city,
                temperature,
                unit,
                data.condition,
                data.humidity,
                data.recommendedItems
        );
    }

    @Tool(name = "getTravelTips", description = "Get travel recommendations and tips for a destination")
    public TravelTips getTravelTips(String destination) {

        Map<String, TravelData> tipsDb = Map.of(
                "paris", new TravelData(
                        "Spring (April-June) or Fall (September-October)",
                        List.of("Eiffel Tower", "Louvre Museum", "Notre-Dame", "Montmartre"),
                        List.of("Croissants and café culture", "French wine", "Escargot", "Macarons"),
                        "Learn basic French phrases, validate metro tickets, tip 5-10%, visit museums early"
                ),
                "tokyo", new TravelData(
                        "Spring (March-May) for cherry blossoms or Fall (September-November)",
                        List.of("Shibuya Crossing", "Senso-ji Temple", "Tokyo Skytree", "Tsukiji Market"),
                        List.of("Sushi and sashimi", "Ramen", "Matcha desserts", "Yakitori"),
                        "Get a JR Pass, follow etiquette (no tipping, quiet on trains), learn basic Japanese"
                ),
                "new york", new TravelData(
                        "Fall (September-November) for pleasant weather",
                        List.of("Central Park", "Statue of Liberty", "Times Square", "Brooklyn Bridge"),
                        List.of("New York pizza", "Bagels", "Hot dogs", "Pastrami sandwiches"),
                        "Use subway system, tip 15-20%, book Broadway tickets in advance, walk everywhere"
                ),
                "london", new TravelData(
                        "Summer (June-August) for best weather",
                        List.of("Big Ben", "British Museum", "Tower of London", "Buckingham Palace"),
                        List.of("Fish and chips", "Afternoon tea", "Sunday roast", "Sticky toffee pudding"),
                        "Get an Oyster card, mind the gap, tip 10-12% at restaurants, bring an umbrella"
                ),
                "amsterdam", new TravelData(
                        "Spring (April-May) for tulip season",
                        List.of("Anne Frank House", "Van Gogh Museum", "Canal cruises", "Vondelpark"),
                        List.of("Stroopwafels", "Dutch cheese", "Herring", "Poffertjes"),
                        "Rent a bike, watch for trams, book museums in advance, avoid tourist traps"
                )
        );

        TravelData data = tipsDb.getOrDefault(
                destination.toLowerCase(),
                new TravelData(
                        "Research seasonal weather for best time to visit",
                        List.of("Local landmarks", "Historical sites", "Cultural attractions"),
                        List.of("Local cuisine specialties"),
                        "Research visa requirements, learn basic local phrases, respect local customs"
                )
        );

        return new TravelTips(
                destination,
                data.bestTime,
                data.mustSee,
                data.mustTry,
                data.tips
        );
    }


    @Tool(name = "shouldPackUmbrella", description = "Check if you should pack an umbrella based on weather conditions")
    public UmbrellaRecommendation shouldPackUmbrella(String city) {
        WeatherInfo weather = getWeather(city, "celsius");

        boolean needUmbrella = weather.condition().toLowerCase().contains("rain")
                || weather.humidity() > 75;

        String reason = needUmbrella
                ? "High chance of rain or high humidity (" + weather.humidity() + "%)"
                : "Weather looks clear, but pack a compact one just in case";

        return new UmbrellaRecommendation(city, needUmbrella, reason, weather.condition());
    }


    @Tool(name = "compareWeather", description = "Compare weather between two cities")
    public WeatherComparison compareWeather(String city1, String city2) {

        WeatherInfo weather1 = getWeather(city1, "celsius");
        WeatherInfo weather2 = getWeather(city2, "celsius");

        int tempDiff = Math.abs(weather1.temperature() - weather2.temperature());
        String warmerCity = weather1.temperature() > weather2.temperature() ? city1 : city2;

        String comparison = String.format(
                "%s is %d°C warmer than %s. %s has %s weather while %s has %s weather.",
                warmerCity, tempDiff,
                warmerCity.equals(city1) ? city2 : city1,
                city1, weather1.condition(),
                city2, weather2.condition()
        );

        return new WeatherComparison(weather1, weather2, comparison);
    }
}
