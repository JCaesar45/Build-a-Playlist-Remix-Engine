# Playlist Remix Engine - Python

def flatten_playlists(playlists):
    if not isinstance(playlists, list):
        return []
    
    flat_tracks = []
    
    for p_index, playlist in enumerate(playlists):
        if not isinstance(playlist, list):
            continue
        for t_index, track in enumerate(playlist):
            if isinstance(track, dict):
                track_copy = track.copy()
                track_copy['source'] = [p_index, t_index]
                flat_tracks.append(track_copy)
    
    return flat_tracks


def score_tracks(tracks):
    if not isinstance(tracks, list):
        return []
    
    scored = []
    for track in tracks:
        track_copy = track.copy()
        track_copy['score'] = track['votes'] * 10 - abs(track['bpm'] - 120)
        scored.append(track_copy)
    return scored


def dedupe_tracks(tracks):
    if not isinstance(tracks, list):
        return []
    
    seen = set()
    unique = []
    
    for track in tracks:
        if track['trackId'] not in seen:
            seen.add(track['trackId'])
            unique.append(track)
    
    return unique


def enforce_artist_quota(tracks, max_per_artist):
    if not isinstance(tracks, list):
        return []
    if not isinstance(max_per_artist, (int, float)) or max_per_artist < 1:
        return tracks[:]
    
    artist_count = {}
    result = []
    
    for track in tracks:
        artist = track['artist']
        count = artist_count.get(artist, 0)
        
        if count < max_per_artist:
            result.append(track)
            artist_count[artist] = count + 1
    
    return result


def build_schedule(tracks):
    if not isinstance(tracks, list):
        return []
    
    return [
        {"slot": i + 1, "trackId": track["trackId"]}
        for i, track in enumerate(tracks)
    ]


def remix_playlist(playlists, max_per_artist):
    flattened = flatten_playlists(playlists)
    scored = score_tracks(flattened)
    deduped = dedupe_tracks(scored)
    quota_enforced = enforce_artist_quota(deduped, max_per_artist)
    return build_schedule(quota_enforced)


# Example
if __name__ == "__main__":
    example_playlists = [
        [
            {"trackId": "t1", "artist": "Artist A", "title": "Song 1", "votes": 15, "bpm": 118},
            {"trackId": "t2", "artist": "Artist B", "title": "Song 2", "votes": 8, "bpm": 125}
        ],
        [
            {"trackId": "t1", "artist": "Artist A", "title": "Song 1", "votes": 20, "bpm": 118},
            {"trackId": "t3", "artist": "Artist A", "title": "Song 3", "votes": 12, "bpm": 122}
        ]
    ]
    
    print(remix_playlist(example_playlists, 2))
