package esy.graphql;

import esy.api.owner.QOwner;
import esy.api.shared.QAddress;
import esy.api.shared.QOption;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("fast")
class GraphqlBuilderTest {

    @Test
    void queryWithoutSelection() {
        final var json = GraphqlBuilder.query("countContact")
                .writeJson();
        assertEquals("""
                {countContact}""", json);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "R2D2",
            "a\"b\\c\nd\te"
    })
    void queryAddFieldValue(final String name) {
        final var json = GraphqlBuilder.query("contactByName")
                .setArgument("name", name)
                .addField(QOwner.owner.id)
                .addField(QOwner.owner.name)
                .writeJson();
        assertEquals("""
                {contactByName(name: "%s") { id name }}"""
                .formatted(escapeGraphqlString(name)),
                json);
    }

    @Test
    void queryAddFieldObject() {
        final var id = UUID.fromString("22b57b9d-a001-1e47-555c-486f8862d91f");
        final var json = GraphqlBuilder.query("contactById")
                .setArgument("id", id)
                .addField(QOwner.owner.address, s -> s
                        .addField(QAddress.address.street)
                        .addField(QAddress.address.zip)
                        .addField(QAddress.address.city)
                        .addField(QAddress.address.country))
                .writeJson();
        assertEquals("""
                {contactById(id: "22b57b9d-a001-1e47-555c-486f8862d91f") { address { street zip city country } }}""",
                json);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "R2D2",
            "a\"b\\c\nd\te"
    })
    void mutationSetValue(final String externalId) {
        final var json = GraphqlBuilder.mutation("createOwner")
                .setArgument("input", i -> i
                        .setValue("externalId", externalId))
                .addField(QOwner.owner.id)
                .writeJson();
        assertEquals("""
                mutation { createOwner(input: {externalId: "%s"}) { id } }"""
                .formatted(escapeGraphqlString(externalId)),
                json);
    }

    @Test
    void namedMutationWithVariableArguments() {
        final var json = GraphqlBuilder.mutation("attachInvoice")
                .operationName("AttachInvoice")
                .setVariableArgument("saleId", "ID!")
                .setVariableArgument("input", "AttachInvoiceInput!")
                .addField("saleId")
                .addField("recipientId")
                .writeJson();
        assertEquals("""
                mutation AttachInvoice($saleId: ID!, $input: AttachInvoiceInput!) { attachInvoice(saleId: $saleId, input: $input) { saleId recipientId } }""", json);
    }

    @Test
    void queryWithVariableArgument() {
        final var json = GraphqlBuilder.query("contactByName")
                .setVariableArgument("name", "String!")
                .addField("id")
                .writeJson();
        assertEquals("""
                query($name: String!) { contactByName(name: $name) { id } }""", json);
    }

    @Test
    void replacingVariableArgumentRemovesItsDeclaration() {
        final var json = GraphqlBuilder.query("contactByName")
                .setVariableArgument("name", "String!")
                .setArgument("name", "Pat")
                .addField("id")
                .writeJson();
        assertEquals("""
                {contactByName(name: "Pat") { id }}""", json);
    }

    private static String escapeGraphqlString(final String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Test
    void mutationSetObject() {
        final var json = GraphqlBuilder.mutation("createOwner")
                .setArgument("input", i -> i
                        .setObject("customer", c -> c
                                .setValue("name", "Max Mustermann")))
                .addField(QOwner.owner.id)
                .writeJson();
        assertEquals("""
                mutation { createOwner(input: {customer: {name: "Max Mustermann"}}) { id } }""",
                json);
    }

    @Test
    void mutationSetArrayOfStrings() {
        final var json = GraphqlBuilder.mutation("createOwner")
                .setArgument("input", i -> i
                        .setArray("allLabel", a -> a
                                .add("vip")
                                .add("retail")))
                .addField(QOwner.owner.id)
                .writeJson();
        assertEquals("""
                mutation { createOwner(input: {allLabel: ["vip", "retail"]}) { id } }""",
                json);
    }

    @Test
    void mutationSetArrayOfObjects() {
        final var json = GraphqlBuilder.mutation("createOwner")
                .setArgument("input", i -> i
                        .setArray("allOption", a -> a
                                .add(o -> o
                                        .setValue("key", "color")
                                        .setValue("value", "red"))
                                .add(o -> o
                                        .setValue("key", "size")
                                        .setValue("value", "L"))))
                .addField(QOwner.owner.id)
                .writeJson();
        assertEquals("""
                mutation { createOwner(input: {allOption: [{key: "color", value: "red"}, {key: "size", value: "L"}]}) { id } }""",
                json);
    }

    @Test
    void mutationAddFieldValue() {
        final var json = GraphqlBuilder.mutation("createOwner")
                .addField(QOwner.owner.id)
                .addField(QOwner.owner.name)
                .addField(QOwner.owner.allPet)
                .writeJson();
        assertEquals("""
                mutation { createOwner { id name allPet } }""",
                json);
    }

    @Test
    void mutationAddFieldObject() {
        final var json = GraphqlBuilder.mutation("createOwner")
                .addField(QOwner.owner, s -> s
                        .addField(QOwner.owner.allPet, o -> o
                                .addField(QOption.option.key)
                                .addField(QOption.option.value)))
                .writeJson();
        assertEquals("""
                mutation { createOwner { owner { allPet { key value } } } }""",
                json);
    }
}
