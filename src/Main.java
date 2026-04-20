import java.util.*;

public class Main {

    public static void main(String[] args)
    {
        Random rand = new Random();
        int capacity = 20;
        Student[] studentsArray = new Student[capacity];
        int currentSize = 0;

        for (int i = 0; i < capacity; i++)
        {
            Student s = new Student();
            s.surname = Surnames.values()[rand.nextInt(Surnames.values().length)];
            s.isMale = rand.nextBoolean();
            if (s.isMale) s.name = MaleNames.values()[rand.nextInt(MaleNames.values().length)].name();
            else s.name = FemaleNames.values()[rand.nextInt(FemaleNames.values().length)].name();
            s.group = rand.nextInt(5) + 1;
            s.gradeBookNum = 1000 + rand.nextInt(9000);
            int insertIndex = findInsertIndex(studentsArray, currentSize, s);
            for (int j = currentSize; j > insertIndex; j--)
            {
                studentsArray[j] = studentsArray[j - 1];
            }
            studentsArray[insertIndex] = s;
            currentSize++;
        }

        System.out.println("\nStudents array:");
        printArray(studentsArray, currentSize);
        int targetGradeBook = -1;
        for (int i = 0; i < currentSize; i++)
        {
            if (studentsArray[i].isMale)
            {
                targetGradeBook = studentsArray[i].gradeBookNum;
                break;
            }
        }

        System.out.println("\nSearching for male grade book num: " + targetGradeBook);
        Student foundStudent = interpolationSearchMales(studentsArray, currentSize, targetGradeBook);
        if (foundStudent != null)
        {
            System.out.println(" found " + foundStudent.name + " " + foundStudent.surname + " number " + foundStudent.gradeBookNum);
        }
        else
        {
            System.out.println("failed to find");
        }
        BST bst = new BST();
        System.out.println("adding students to BST root");
        for (int i = 0; i < 10; i++)
        {
            bst.insertRoot(studentsArray[i]);
        }

        System.out.println("\nTree after (by width)");
        bst.printLevelOrder();

        int searchGroup = studentsArray[0].group;
        System.out.println("\nsearch by key group:" + searchGroup);
        Node foundNode = bst.search(searchGroup);
        if (foundNode != null)
        {
            System.out.println("found student: " + foundNode.student.name + " group:" + foundNode.student.group);
        }
        else
        {
            System.out.println("Node not found.");
        }

        bst.balanceTree();
        System.out.println("\nTree after balancing (width)");
        bst.printLevelOrder();

        System.out.println("\nsearch by key group:" + searchGroup);
        foundNode = bst.search(searchGroup);
        if (foundNode != null)
        {
            System.out.println("found " + foundNode.student.name + " group:" + foundNode.student.group);
        } else
        {
            System.out.println("node not found");
        }
    }
    // 1

    private static int findInsertIndex(Student[] arr, int size, Student s)
    {
        for (int i = 0; i < size; i++)
        {
            if (!arr[i].isMale && s.isMale) continue;
            if (arr[i].isMale && !s.isMale) return i;
            if (arr[i].isMale == s.isMale)
            {
                if (s.gradeBookNum < arr[i].gradeBookNum) return i;
            }
        }
        return size;
    }

    private static Student interpolationSearchMales(Student[] arr, int size, int key)
    {
        int low = 0;
        int high = size - 1;
        while (low <= high && !arr[low].isMale) low++;
        while (low <= high && key >= arr[low].gradeBookNum && key <= arr[high].gradeBookNum)
        {
            if (low == high)
            {
                if (arr[low].gradeBookNum == key) return arr[low];
                return null;
            }
            int pos = low + (((key - arr[low].gradeBookNum) * (high - low)) / (arr[high].gradeBookNum - arr[low].gradeBookNum));
            if (arr[pos].gradeBookNum == key) return arr[pos];
            if (arr[pos].gradeBookNum < key) low = pos + 1;
            else high = pos - 1;
        }
        return null;
    }

    private static void printArray(Student[] arr, int size)
    {
        for (int i = 0; i < size; i++)
        {
            System.out.printf("Sex: %-7s | grade book number: %d | group: %d | %s %s\n",
                    (arr[i].isMale ? "male" : "female"), arr[i].gradeBookNum, arr[i].group, arr[i].name, arr[i].surname);
        }
    }
}

class Student
{
    Surnames surname;
    String name;
    int group;
    boolean isMale;
    int gradeBookNum; //номер залікової книжки
}

enum Surnames { Johnson, Thomson, Alison, Jackson, Allen, Bateman, Holland, Barns, Rogers, Peterson, Wilson, Wong }
enum MaleNames { John, Tom, Jack, Paul, Roger, Peter, Joe, William, Patrick, Rick, Jimmy }
enum FemaleNames { Ana, Hannah, Jeannie, Louis, Paula, Ezilabeth, Marrie, Martha, Margareth, Sophie, Skyler }


class Node
{
    Student student;
    Node left, right;

    public Node(Student student)
    {
        this.student = student;
        left = right = null;
    }
}

class BST//Binary Search Tree
{
    Node root;
    private Node rotateRight(Node y)
    {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        return x;
    }

    private Node rotateLeft(Node x)
    {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        return y;
    }

    public void insertRoot(Student student)
    {
        root = insertRootRec(root, student);
    }

    private Node insertRootRec(Node node, Student student)
    {
        if (node == null) return new Node(student);

        // group number-key
        if (student.group < node.student.group)
        {
            node.left = insertRootRec(node.left, student);
            node = rotateRight(node);
        } else
        {
            node.right = insertRootRec(node.right, student);
            node = rotateLeft(node);
        }
        return node;
    }

    public Node search(int groupKey)
    {
        Node current = root;
        while (current != null)
        {
            if (groupKey == current.student.group) return current;
            else if (groupKey < current.student.group) current = current.left;
            else current = current.right;
        }
        return null;
    }
    public void printLevelOrder()
    {
        if (root == null)
        {
            System.out.println("empty tree");
            return;
        }
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);

        while (!queue.isEmpty())
        {
            Node tempNode = queue.poll();
            System.out.print("[group " + tempNode.student.group + " : " + tempNode.student.name + "] ");

            if (tempNode.left != null) queue.add(tempNode.left);
            if (tempNode.right != null) queue.add(tempNode.right);
        }
        System.out.println();
    }
    public void balanceTree()
    {
        List<Node> nodes = new ArrayList<>();
        storeBSTNodes(root, nodes);
        root = buildBalancedTree(nodes, 0, nodes.size() - 1);
    }

    private void storeBSTNodes(Node root, List<Node> nodes)
    {
        if (root == null) return;
        storeBSTNodes(root.left, nodes);
        nodes.add(root);
        storeBSTNodes(root.right, nodes);
    }

    private Node buildBalancedTree(List<Node> nodes, int start, int end)
    {
        if (start > end) return null;
        int mid = (start + end) / 2;
        Node node = nodes.get(mid);
        node.left = buildBalancedTree(nodes, start, mid - 1);
        node.right = buildBalancedTree(nodes, mid + 1, end);
        return node;
    }
}