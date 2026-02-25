package cs2110;

import cs2110.WebsiteData.VisitRecord;
import cs2110.WebsiteData.DeduplicationPolicy;
import java.time.LocalDateTime;
import java.util.Comparator;

import static cs2110.WebsiteData.BY_TIMESTAMP;
import static cs2110.WebsiteData.DeduplicationPolicy.*;

/**
 * Utilities for deduplicating, sorting, and searching `VisitRecord` data.
 */
public class WebsiteUtilities {

    /**
     * Returns the index `i` with `0 <= i <= visits.length` such that `visits[..i)` all occurred
     * strictly before timestamp `t` and `visits[i..]` all occurred at or after timestamp `t`. No
     * modifications are made to the array `visits` as a result of this method. Requires that
     * `visits` is sorted using `WebsiteData.BY_TIMESTAMP`.
     */
    static int lowerBoundTimestamp(VisitRecord[] visits, LocalDateTime t) {
        return lowerBoundTimestampRecursive(visits, new VisitRecord("", t), 0, visits.length);
    }


    static int lowerBoundTimestampRecursive(VisitRecord[] visits, VisitRecord v, int l, int r) {

        if( l==r) {
            return l;
        }
        int mid = (l+r) / 2;
        if(BY_TIMESTAMP.compare(visits[mid], v) < 0) {
            // mid is before target, so answer is somewhere in right half
            return lowerBoundTimestampRecursive(visits, v, mid + 1, r);
        } else {
            // mid is at or after target. mid might be the answer, but check left too
            return lowerBoundTimestampRecursive(visits, v, l, mid);
        }
    }


    /**
     * Returns the index `i` with `0 <= i <= visits.length` such that `visits[..i)` all occurred
     * at or before timestamp `t` and `visits[i..]` all occurred strictly after timestamp `t`. No
     * modifications are made to the array `visits` as a result of this method. Requires that
     * `visits` is sorted using `WebsiteData.BY_TIMESTAMP`.
     */
    static int upperBoundTimestamp(VisitRecord[] visits, LocalDateTime t) {
        return upperBoundRecursive(visits, new VisitRecord("", t), 0, visits.length);
    }

    static int upperBoundRecursive(VisitRecord[] visits, VisitRecord v, int l, int r) {
        if( l==r) {
            return l;
        }
        int mid = (l+r) / 2;
        if(BY_TIMESTAMP.compare(visits[mid], v) <= 0) {
            // mid is before target, so answer is somewhere in right half
            return upperBoundRecursive(visits, v, mid + 1, r);
        } else {
            // mid is at or after target. mid might be the answer, but check left too
            return upperBoundRecursive(visits, v, l, mid);
        }
    }






    /**
     * Returns a reference to *new* array comprising the sorted (and possibly deduplicated) entries
     * of the given `visits` array. No modifications are made to the `visits` array as a result of
     * this method. The entries of the new array are sorted in the ascending order of the given
     * Comparator `cmp`.
     * <p> - If `policy == KEEP_ALL` then all entries of `visits` are present in the returned array,
     * and the order of equivalent elements is preserved.
     * <p> - If `policy == KEEP_FIRST`, then among all sets of equivalent entries of `visits` under
     * `cmp`, only the entry with the smallest index in `visits` is present in the returned array.
     * <p> - If `policy == KEEP_LAST`, then among all sets of equivalent entries of `visits` under
     * `cmp`, only the entry with the largest index in `visits` is present in the returned array.
     * <p> The length of the returned array will be chosen to exactly store its contents with no
     * trailing empty entries.
     */
    static VisitRecord[] deduplicatingSort(VisitRecord[] visits, Comparator<VisitRecord> cmp,
            DeduplicationPolicy policy) {
        // TODO 5a: Call dedupMergeSortRecursive(), passing in a copy of the `visits` array. Use its
        //  return value to obtain the return value for this method.
        VisitRecord[] copy = new VisitRecord[visits.length];
        System.arraycopy(visits, 0, copy, 0, visits.length);
        VisitRecord[] work = new VisitRecord[(visits.length / 2) + 1];
        int k = dedupMergeSortRecursive(copy, work, 0, copy.length, cmp, policy);
        VisitRecord[] result = new VisitRecord[k];
        System.arraycopy(copy, 0, result, 0, k);
        return result;

    }

    /**
     * Uses the merge sort algorithm to recursively sort `visits[begin..end)` in ascending order
     * according to the given Comparator `cmp`, while deduplicating the data according to the given
     * `policy`. Stores the sorted (and possibly deduplicated) data in `visits[begin..k)` and
     * returns `k`. The `work` array is shared by all calls to `merge()`. Requires that
     * `work.length > (end - begin) / 2`, and `0 <= begin <= end <= visits.length`.
     */
     static int dedupMergeSortRecursive(VisitRecord[] visits, VisitRecord[] work, int begin, int end,
            Comparator<VisitRecord> cmp, DeduplicationPolicy policy) {

         if(end - begin <= 1) {return end;}

         int mid = begin + (end - begin)/2; //midpoint

         int leftEnd = dedupMergeSortRecursive(visits, work, begin, mid, cmp, policy); //sort the left half.
         int rightEnd = dedupMergeSortRecursive(visits, work, mid, end, cmp, policy); //sort the right half.
         return merge(visits, work, begin, leftEnd, mid, rightEnd, cmp, policy);


    }

    /**
     * Merges the sorted ranges `visits[leftBegin..leftEnd)` and `visits[rightBegin..rightEnd)` in
     * ascending order according to the given Comparator `cmp`,  while deduplicating the data
     * according to the given `policy`. Stores the merged (and possibly deduplicated) data in
     * `visits[leftBegin..k)` and returns `k`. No entries of `visits` outside `visits[leftBegin..k)`
     * are modified as a result of this method. Requires that `work.length >= leftEnd - leftBegin`,
     * `0 <= leftBegin < leftEnd <= rightBegin < rightEnd <= visits.length`, and
     * `visits[leftBegin..leftEnd)` and `visits[rightBegin..rightEnd)` are sorted and deduplicated
     * according to the given `cmp` and `policy`.
     */
    @SuppressWarnings("SameParameterValue")
    static int merge(VisitRecord[] visits, VisitRecord[] work, int leftBegin, int leftEnd,
            int rightBegin, int rightEnd, Comparator<VisitRecord> cmp, DeduplicationPolicy policy) {

        //copy the left half of visits[] into work[]
        System.arraycopy(visits, leftBegin, work, 0, leftEnd - leftBegin);

        int output = leftBegin;
        int rightPointer = rightBegin;
        int leftPointer = 0;

        while(leftPointer < (leftEnd - leftBegin) && rightPointer < rightEnd){
            int comparison = cmp.compare(work[leftPointer], visits[rightPointer]);

            if(comparison < 0) {
                visits[output] = work[leftPointer];
                leftPointer++;
                output++;
            } else if(comparison > 0) {
                visits[output] = visits[rightPointer];
                rightPointer++;
                output++;
            } else {
                //the case where they are equal. (duplicates).
                if(policy == KEEP_FIRST) {
                    //keep the left hand side.
                    visits[output] = work[leftPointer];
                    leftPointer++;
                    rightPointer++;
                    output++;

                } else if (policy == KEEP_LAST) {
                    //keep the right hand side.
                    visits[output] = visits[rightPointer];
                    rightPointer++;
                    leftPointer++;
                    output++;

                } else {
                    //keep_all case.
                    visits[output] = work[leftPointer];
                    output++;
                    visits[output] = visits[rightPointer];
                    output++;
                    rightPointer++;
                    leftPointer++;
                }
            }
        }

        while (leftPointer < (leftEnd - leftBegin)) {
            visits[output] = work[leftPointer];
            output++;
            leftPointer++;

        }

        while (rightPointer < rightEnd) {
            visits[output] = visits[rightPointer];
            output++;
            rightPointer++;

        }

        return output;

    }
}