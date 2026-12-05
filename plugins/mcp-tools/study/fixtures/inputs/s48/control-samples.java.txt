public class Samples {
  public static int firstPositive(int[] xs) {
    int i = 0;
    while (true) {
      if (xs[i] > 0) {
        return xs[i];
      }
      i = i + 1;
    }
  }
  public static int countdown(int n) {
    int steps;
    while (true) {
      steps = n;
      if (n <= 0) {
        break;
      }
      n = n - 1;
    }
    return steps;
  }
  public static int spin(int n) {
    while (true) {
      n = n + 1;
    }
    return n;
  }
  public static int once(int a) {
    while (true) {
      a = a * 2;
      break;
    }
    return a;
  }
  public static int pick(int a) {
    int r;
    if (a > 0) {
      r = 1;
    } else if (a < 0) {
      r = -1;
    }
    return r;
  }
  public static int sign(int a) {
    int r;
    if (a > 0) {
      r = 1;
    } else if (a < 0) {
      r = -1;
    } else {
      r = 0;
    }
    return r;
  }
  public static String name(int a) {
    int b = a % 10;
    if (b == 1) {
      return "one";
    } else {
      return "many";
    }
  }
}
