import java.util.*;

public class PlaylistRemixEngine {

    public static List<Map<String, Object>> flattenPlaylists(List<List<Map<String, Object>>> playlists) {
        if (playlists == null) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> flatTracks = new ArrayList<>();

        for (int pIndex = 0; pIndex < playlists.size(); pIndex++) {
            List<Map<String, Object>> playlist = playlists.get(pIndex);
            if (playlist == null) continue;

            for (int tIndex = 0; tIndex < playlist.size(); tIndex++) {
                Map<String, Object> track = playlist.get(tIndex);
                if (track != null) {
                    Map<String, Object> newTrack = new HashMap<>(track);
                    newTrack.put("source", Arrays.asList(pIndex, tIndex));
                    flatTracks.add(newTrack);
                }
            }
        }
        return flatTracks;
    }

    public static List<Map<String, Object>> scoreTracks(List<Map<String, Object>> tracks) {
        if (tracks == null) return new ArrayList<>();

        List<Map<String, Object>> scored = new ArrayList<>();

        for (Map<String, Object> track : tracks) {
            Map<String, Object> newTrack = new HashMap<>(track);
            int votes = (int) track.get("votes");
            int bpm = (int) track.get("bpm");
            int score = votes * 10 - Math.abs(bpm - 120);
            newTrack.put("score", score);
            scored.add(newTrack);
        }
        return scored;
    }

    public static List<Map<String, Object>> dedupeTracks(List<Map<String, Object>> tracks) {
        if (tracks == null) return new ArrayList<>();

        Set<String> seen = new HashSet<>();
        List<Map<String, Object>> unique = new ArrayList<>();

        for (Map<String, Object> track : tracks) {
            String trackId = (String) track.get("trackId");
            if (!seen.contains(trackId)) {
                seen.add(trackId);
                unique.add(track);
            }
        }
        return unique;
    }

    public static List<Map<String, Object>> enforceArtistQuota(List<Map<String, Object>> tracks, int maxPerArtist) {
        if (tracks == null) return new ArrayList<>();
        if (maxPerArtist < 1) return new ArrayList<>(tracks);

        Map<String, Integer> artistCount = new HashMap<>();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> track : tracks) {
            String artist = (String) track.get("artist");
            int count = artistCount.getOrDefault(artist, 0);

            if (count < maxPerArtist) {
                result.add(track);
                artistCount.put(artist, count + 1);
            }
        }
        return result;
    }

    public static List<Map<String, Object>> buildSchedule(List<Map<String, Object>> tracks) {
        if (tracks == null) return new ArrayList<>();

        List<Map<String, Object>> schedule = new ArrayList<>();

        for (int i = 0; i < tracks.size(); i++) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("slot", i + 1);
            entry.put("trackId", tracks.get(i).get("trackId"));
            schedule.add(entry);
        }
        return schedule;
    }

    public static List<Map<String, Object>> remixPlaylist(List<List<Map<String, Object>>> playlists, int maxPerArtist) {
        List<Map<String, Object>> flattened = flattenPlaylists(playlists);
        List<Map<String, Object>> scored = scoreTracks(flattened);
        List<Map<String, Object>> deduped = dedupeTracks(scored);
        List<Map<String, Object>> quotaEnforced = enforceArtistQuota(deduped, maxPerArtist);
        return buildSchedule(quotaEnforced);
    }

    // Example usage
    public static void main(String[] args) {
        // You can add test data here similar to the JS/Python examples
        System.out.println("Playlist Remix Engine ready.");
    }
}
