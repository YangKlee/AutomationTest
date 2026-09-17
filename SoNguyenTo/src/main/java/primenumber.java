import java.util.ArrayList;
import java.util.List;

public class primenumber {
    public void showResult(List<Integer> list)
    {
        for(Integer i: list)
        {
            System.out.println(i + " ");
        }

    }
    public static boolean isPrime(int n) {
        if (n < 2) {
            return false;
        }
        for (int i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }
    public List<Integer> soNguyenToNhoHonN(int n)
    {
        List<Integer> list = new ArrayList<>();
        for (int i = 2; i < n; i++) {
            if(isPrime(i))
            {
                list.add(i);
            }
        }
        return list;
    }
    public List<Integer> nSoNguyenToDauTien(int n) {
        List<Integer> list = new ArrayList<>();

        int number = 2;

        while (list.size() < n) {
            if (isPrime(number)) {
                list.add(number);
            }

            number++;
        }

        return list;
    }
    public List<Integer> soNguyenTo5ChuSo() {
        List<Integer> list = new ArrayList<>();

        for (int i = 10000; i <= 99999; i++) {
            if (isPrime(i)) {
                list.add(i);
            }
        }

        return list;
    }
    public List<Integer> phanTichThuaSoNguyenTo(int n) {
        List<Integer> factors = new ArrayList<>();

        for (int i = 2; i * i <= n; i++) {
            while (n % i == 0) {
                factors.add(i);
                n /= i;
            }
        }

        if (n > 1) {
            factors.add(n);
        }

        return factors;
    }
    public int tongChuSo(int n) {
        n = Math.abs(n);

        int sum = 0;

        while (n > 0) {
            sum += n % 10;
            n /= 10;
        }

        return sum;
    }
    public boolean isPalindrome(int n) {
        int original = n;
        int reversed = 0;

        while (n > 0) {
            int digit = n % 10;
            reversed = reversed * 10 + digit;
            n /= 10;
        }

        return original == reversed;
    }
    public List<Integer> soThuanNghich6ChuSo() {
        List<Integer> list = new ArrayList<>();

        for (int i = 100000; i <= 999999; i++) {
            if (isPalindrome(i)) {
                list.add(i);
            }
        }

        return list;
    }
    public List<Integer> fibonacciNguyenToNhoHonN(int n) {
        List<Integer> list = new ArrayList<>();

        int a = 0;
        int b = 1;

        while (a < n) {
            if (isPrime(a)) {
                list.add(a);
            }

            int next = a + b;
            a = b;
            b = next;
        }

        return list;
    }
    public void main(String[] args) {
        showResult(soNguyenToNhoHonN(10));
    }
}
