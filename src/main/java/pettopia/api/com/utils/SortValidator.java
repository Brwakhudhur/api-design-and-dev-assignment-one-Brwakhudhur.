package pettopia.api.com.utils;

import java.util.Set;

/**
 * Utility class for validating and normalizing sort parameters.
 */
public class SortValidator {

    private static final Set<String> VALID_SORTS = Set.of(
            "default", "priceAsc", "priceDesc", "rating", "trending"
    );


    /**
     * Normalizes a sort parameter. If invalid or null, returns "default".
     *
     * @param sort the sort parameter to normalize
     * @return the normalized sort parameter, or "default" if invalid
     */
    public static String normalize(String sort) {
        if (sort == null || sort.isBlank()) {
            return "default";
        }
        sort = sort.trim().toLowerCase();
        return VALID_SORTS.contains(sort) ? sort : "default";
    }
}

