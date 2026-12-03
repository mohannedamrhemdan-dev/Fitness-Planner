package service;

// Recovery & Exhaustion Score (0-100). Calculation rules:
//   Sleep            up to 40 points: 8 hours or more = 40, each hour less = 5 points less
//   Soreness         up to 25 points: 1 (no pain) = 25 ... 5 (very sore) = 0
//   Energy           up to 20 points: 5 (great) = 20 ... 1 (exhausted) = 0
//   Recent training  up to 15 points: training load of the last 3 days.
//                    Load = minutes x load per minute (depends on exercise type and intensity).
//                    Load 0 = 15 points, load 180 or more = 0 points.
// Recommendation: 75-100 = Train Hard, 50-74 = Train Light, 0-49 = Rest.
public class RecoveryService {

    // TODO: write this class. See CLASS_GUIDE.md for its fields and methods.

}
