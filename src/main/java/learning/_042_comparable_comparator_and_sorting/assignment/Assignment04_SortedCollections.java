package learning._042_comparable_comparator_and_sorting.assignment;

import java.util.*;

/**
 * ASSIGNMENT 4 - TreeSet / TreeMap / PriorityQueue
 * -------------------------------------------------
 * a) salaryOrderedSet: return a TreeSet<Employee> ordered by salary DESC that does NOT drop
 *    employees with equal salary (hint: tie-breaker by id). Size must be 6.
 * b) topN: return the top-N highest paid employees using a PriorityQueue (min-heap of size N)
 *    OR any approach you like. Result sorted by salary DESC.
 * c) groupByDeptSorted: Map<String, List<Employee>> with TreeMap (dept ASC), each list sorted by name.
 * d) highestPaidBelow: using a TreeSet<Double> of salaries, return the highest salary strictly
 *    below the given limit (use lower()), or null if none.
 */
public class Assignment04_SortedCollections {

    public static TreeSet<Employee> salaryOrderedSet(List<Employee> list) {
        // TODO
        //throw new UnsupportedOperationException("TODO");
        TreeSet<Employee> re = new TreeSet<>(
                (a, b)->{
                    if(a.getSalary()==b.getSalary()){
                        return Integer.compare(a.getId(), b.getId());
                    }else{
                        return Double.compare(b.getSalary(), a.getSalary());
                    }
                }
        );
        for(Employee e : list){
            re.add(e);
        }
        return re;
    }

    public static List<Employee> topN(List<Employee> list, int n) {
        // TODO
        //throw new UnsupportedOperationException("TODO");
        PriorityQueue<Employee> pq =
                new PriorityQueue<>(Comparator.comparingDouble(Employee::getSalary));

        for (Employee emp : list) {

            pq.offer(emp);

            if (pq.size() > n) {
                pq.poll();
            }
        }

        List<Employee> result = new ArrayList<>(pq);

        result.sort(
                Comparator.comparingDouble(Employee::getSalary).reversed()
        );

        return result;
    }

    public static Map<String, List<Employee>> groupByDeptSorted(List<Employee> list) {
        // TODO
        //throw new UnsupportedOperationException("TODO");
        Map<String, List<Employee>> result = new TreeMap<>();

        for (Employee emp : list) {
            result.computeIfAbsent(emp.getDepartment(), k -> new ArrayList<>())
                    .add(emp);
        }

        // Sort employees by name within each department
        for (List<Employee> employees : result.values()) {
            employees.sort(Comparator.comparing(Employee::getName));
        }

        return result;
    }

    public static Double highestPaidBelow(List<Employee> list, double limit) {
        // TODO
        //throw new UnsupportedOperationException("TODO");
        TreeSet<Double> salaries = new TreeSet<>();

        for (Employee emp : list) {
            salaries.add(emp.getSalary());
        }

        return salaries.lower(limit);
    }

    public static void main(String[] args) {
        List<Employee> l = SampleData.employees();
        System.out.println(salaryOrderedSet(l).size());      // 6
        System.out.println(topN(l, 3));                      // Meera, then 75000 earners
        System.out.println(groupByDeptSorted(l));
        System.out.println(highestPaidBelow(l, 75000));      // 61000.0
    }
}
