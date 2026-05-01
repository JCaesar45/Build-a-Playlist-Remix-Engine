// Playlist Remix Engine - JavaScript

function flattenPlaylists(playlists) {
    if (!Array.isArray(playlists)) {
        return [];
    }
    
    const flatTracks = [];
    
    for (let pIndex = 0; pIndex < playlists.length; pIndex++) {
        const playlist = playlists[pIndex];
        if (!Array.isArray(playlist)) continue;
        
        for (let tIndex = 0; tIndex < playlist.length; tIndex++) {
            const track = playlist[tIndex];
            if (track && typeof track === 'object') {
                flatTracks.push({
                    ...track,
                    source: [pIndex, tIndex]
                });
            }
        }
    }
    
    return flatTracks;
}

function scoreTracks(tracks) {
    if (!Array.isArray(tracks)) return [];
    
    return tracks.map(track => ({
        ...track,
        score: track.votes * 10 - Math.abs(track.bpm - 120)
    }));
}

function dedupeTracks(tracks) {
    if (!Array.isArray(tracks)) return [];
    
    const seen = new Set();
    const unique = [];
    
    for (const track of tracks) {
        if (!seen.has(track.trackId)) {
            seen.add(track.trackId);
            unique.push(track);
        }
    }
    
    return unique;
}

function enforceArtistQuota(tracks, maxPerArtist) {
    if (!Array.isArray(tracks)) return [];
    if (typeof maxPerArtist !== 'number' || maxPerArtist < 1) {
        return tracks; // or [] depending on requirements; returning original is safer
    }
    
    const artistCount = new Map();
    const result = [];
    
    for (const track of tracks) {
        const count = artistCount.get(track.artist) || 0;
        
        if (count < maxPerArtist) {
            result.push(track);
            artistCount.set(track.artist, count + 1);
        }
    }
    
    return result;
}

function buildSchedule(tracks) {
    if (!Array.isArray(tracks)) return [];
    
    return tracks.map((track, index) => ({
        slot: index + 1,
        trackId: track.trackId
    }));
}

function remixPlaylist(playlists, maxPerArtist) {
    const flattened = flattenPlaylists(playlists);
    const scored = scoreTracks(flattened);
    const deduped = dedupeTracks(scored);
    const quotaEnforced = enforceArtistQuota(deduped, maxPerArtist);
    return buildSchedule(quotaEnforced);
}

// Example usage / Test data
const examplePlaylists = [
    [
        { trackId: "t1", artist: "Artist A", title: "Song 1", votes: 15, bpm: 118 },
        { trackId: "t2", artist: "Artist B", title: "Song 2", votes: 8, bpm: 125 }
    ],
    [
        { trackId: "t1", artist: "Artist A", title: "Song 1", votes: 20, bpm: 118 }, // duplicate
        { trackId: "t3", artist: "Artist A", title: "Song 3", votes: 12, bpm: 122 }
    ]
];

console.log(remixPlaylist(examplePlaylists, 2));
