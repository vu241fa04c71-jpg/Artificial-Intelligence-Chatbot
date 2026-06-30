package lib;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A synonym normalization engine that maps words to their canonical forms.
 * <p>
 * Maintains a mapping of synonyms to canonical (normalized) words, enabling
 * consistent term handling across the chatbot. Supports forward lookups
 * (synonym → canonical), batch expansion, and reverse lookups
 * (canonical → all synonyms).
 * </p>
 *
 * @author AI-Chatbot Project
 * @version 1.0
 */
public class SynonymExpander {

    /** Maps synonym words to their canonical form. */
    private final Map<String, String> synonymMap;

    /**
     * Constructs a SynonymExpander and populates the synonym map with 30+ groups.
     */
    public SynonymExpander() {
        synonymMap = new HashMap<>();
        initializeSynonyms();
    }

    /**
     * Populates the synonym map with synonym groups. Each group maps multiple
     * related words to a single canonical form. The canonical word also maps to itself.
     */
    private void initializeSynonyms() {
        // Group 1: happy
        addSynonymGroup("happy", "happy", "glad", "joyful", "pleased", "cheerful", "delighted");

        // Group 2: sad
        addSynonymGroup("sad", "sad", "unhappy", "depressed", "miserable", "gloomy", "sorrowful");

        // Group 3: fast
        addSynonymGroup("fast", "fast", "quick", "rapid", "speedy", "swift");

        // Group 4: slow
        addSynonymGroup("slow", "slow", "sluggish", "gradual", "unhurried");

        // Group 5: smart
        addSynonymGroup("smart", "smart", "intelligent", "clever", "brilliant", "bright", "wise");

        // Group 6: stupid
        addSynonymGroup("stupid", "stupid", "dumb", "foolish", "idiotic");

        // Group 7: big
        addSynonymGroup("big", "big", "large", "huge", "enormous", "massive", "giant");

        // Group 8: small
        addSynonymGroup("small", "small", "tiny", "little", "miniature", "petite");

        // Group 9: good
        addSynonymGroup("good", "good", "great", "excellent", "wonderful", "fantastic",
                "superb", "outstanding", "awesome");

        // Group 10: bad
        addSynonymGroup("bad", "bad", "terrible", "awful", "horrible", "dreadful", "poor");

        // Group 11: help
        addSynonymGroup("help", "help", "assist", "aid", "support");

        // Group 12: start
        addSynonymGroup("start", "start", "begin", "commence", "initiate");

        // Group 13: stop
        addSynonymGroup("stop", "stop", "halt", "cease", "end", "terminate");

        // Group 14: show
        addSynonymGroup("show", "show", "display", "present", "demonstrate", "exhibit");

        // Group 15: talk
        addSynonymGroup("talk", "talk", "speak", "chat", "converse", "discuss");

        // Group 16: look
        addSynonymGroup("look", "look", "see", "view", "watch", "observe", "gaze");

        // Group 17: like
        addSynonymGroup("like", "like", "enjoy", "love", "adore", "prefer");

        // Group 18: dislike
        addSynonymGroup("dislike", "dislike", "hate", "loathe", "detest");

        // Group 19: create
        addSynonymGroup("create", "create", "make", "build", "construct", "develop");

        // Group 20: destroy
        addSynonymGroup("destroy", "destroy", "demolish", "ruin", "wreck");

        // Group 21: understand
        addSynonymGroup("understand", "understand", "comprehend", "grasp", "know");

        // Group 22: error
        addSynonymGroup("error", "error", "mistake", "bug", "fault", "flaw", "defect");

        // Group 23: fix
        addSynonymGroup("fix", "fix", "repair", "solve", "resolve", "correct");

        // Group 24: ask
        addSynonymGroup("ask", "ask", "query", "question", "inquire", "request");

        // Group 25: answer
        addSynonymGroup("answer", "answer", "reply", "respond", "response");

        // Group 26: learn
        addSynonymGroup("learn", "learn", "study", "educate", "train");

        // Group 27: teach
        addSynonymGroup("teach", "teach", "instruct", "educate", "tutor");

        // Group 28: work
        addSynonymGroup("work", "work", "function", "operate", "run");

        // Group 29: break
        addSynonymGroup("break", "break", "crash", "fail", "malfunction");

        // Group 30: angry
        addSynonymGroup("angry", "angry", "furious", "enraged", "irritated", "mad");

        // Group 31: scared
        addSynonymGroup("scared", "scared", "afraid", "frightened", "terrified", "fearful");

        // Group 32: important
        addSynonymGroup("important", "important", "significant", "crucial", "vital", "essential");
    }

    /**
     * Adds a synonym group to the map. All words in the group map to the
     * specified canonical form.
     *
     * @param canonical the canonical (normalized) form
     * @param synonyms  all words in this synonym group (including the canonical form)
     */
    private void addSynonymGroup(String canonical, String... synonyms) {
        for (String synonym : synonyms) {
            synonymMap.put(synonym.toLowerCase(), canonical.toLowerCase());
        }
    }

    /**
     * Expands a single word to its canonical form if a synonym mapping exists.
     * Returns the original word if no synonym is found.
     *
     * @param word the word to expand
     * @return the canonical form, or the original word if not a known synonym
     */
    public String expandWord(String word) {
        if (word == null) {
            return null;
        }
        String lower = word.toLowerCase();
        return synonymMap.getOrDefault(lower, lower);
    }

    /**
     * Expands all terms in the given list to their canonical forms.
     *
     * @param terms the list of terms to expand
     * @return a new list with all terms mapped to their canonical forms
     */
    public List<String> expandTerms(List<String> terms) {
        List<String> expanded = new ArrayList<>();
        if (terms == null) {
            return expanded;
        }
        for (String term : terms) {
            expanded.add(expandWord(term));
        }
        return expanded;
    }

    /**
     * Returns the number of unique canonical forms (synonym groups) in the map.
     *
     * @return the count of unique canonical forms
     */
    public int getSynonymGroupCount() {
        Set<String> uniqueCanonicals = new HashSet<>(synonymMap.values());
        return uniqueCanonicals.size();
    }

    /**
     * Returns all words that map to the given canonical form.
     *
     * @param canonical the canonical form to look up
     * @return a set of all synonym words mapping to this canonical form,
     *         or an empty set if the canonical form is not found
     */
    public Set<String> getSynonymsFor(String canonical) {
        Set<String> result = new HashSet<>();
        if (canonical == null) {
            return result;
        }
        String lowerCanonical = canonical.toLowerCase();
        for (Map.Entry<String, String> entry : synonymMap.entrySet()) {
            if (entry.getValue().equals(lowerCanonical)) {
                result.add(entry.getKey());
            }
        }
        return result;
    }
}
