/** Immutable identity and personal details shared by park staff and visitors. */
public abstract class Person {
    private final String id;
    private final String name;
    private final int age;

    /**
     * Constructs the common part of a person.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param age age in completed years
     */
    protected Person(String id, String name, int age) {
        this.id = Check.id(id);
        this.name = Check.text(name, "Name");
        this.age = Check.minimum(age, 0, "Age");
    }

    /**
     * Returns the stable identifier used for identity within a role.
     *
     * @return the stable identifier
     */
    public final String getId() { return id; }

    /**
     * Returns the name as entered.
     *
     * @return the display name
     */
    public final String getName() { return name; }

    /**
     * Returns age in completed years.
     *
     * @return age in completed years
     */
    public final int getAge() { return age; }

    /** Identity uses the concrete role and its permanent ID. */
    @Override
    public final boolean equals(Object other) {
        return other != null && getClass() == other.getClass() && id.equals(((Person) other).id);
    }

    /** Hashes the same role and ID used by equality. */
    @Override
    public final int hashCode() { return getClass().hashCode() + id.hashCode(); }

    /** Supplies the shared fields for each role's printable description. */
    @Override
    public String toString() { return "id=" + id + ", name=" + name + ", age=" + age; }
}
