import { DryingPredictionCalculator } from './drying-prediction-calculator';
import { WeatherSnapshotResponseDto } from '../weather/dto/weather-snapshot-response.dto';

describe('BR-001 límites de clasificación (auditoría 26/11/2026)', () => {
  it.each([[46, 39, 'BAD'], [45, 40, 'CAUTION'], [16, 69, 'CAUTION'], [15, 70, 'GOOD']])(
    'lluvia %s produce puntaje %s y veredicto %s', (rain, score, verdict) => {
      const weather = {
        location: { id: 'test', label: 'Caso sintético', latitude: null, longitude: null },
        source: 'MOCK', capturedAt: '2026-07-05T14:00:00Z', forecastFor: '2026-07-05T15:00:00Z',
        condition: 'CLEAR', temperatureCelsius: 20, humidityPercent: 45,
        windSpeedKph: 0, rainProbabilityPercent: rain, precipitationMillimeters: 0,
        cloudCoverPercent: 0, forecastLeadMinutes: 60, isStale: false,
      } as WeatherSnapshotResponseDto;
      const result = new DryingPredictionCalculator().calculate({
        clothingType: 'LIGHT_CLOTHES', washingProgram: 'NORMAL', dryingMethod: 'OUTDOOR',
        dryingLocationId: 'OUTDOOR_LINE', weather, earliestHangAt: '2026-07-05T15:00:00Z',
      });
      expect(result.suitabilityScore).toBe(score);
      expect(result.verdict).toBe(verdict);
    },
  );
});
