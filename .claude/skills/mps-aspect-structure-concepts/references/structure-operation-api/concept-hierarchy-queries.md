#### `IS_SUBCONCEPT_OF`
Also known as `is_assignable_to`. Indicates whether a concept is a direct or indirect subconcept of another concept or a concept interface, an interface inherited through any super-concept included. A subconcept is assignable where the superconcept is expected.
Returns a boolean value (`true`/`false`); `true` also when both name the same concept.

Parameters:
```
{
  "conceptRef": "Persistent reference of the concept (SAbstractConcept) or fully qualified concept name",
  "superConceptRef": "Persistent reference of the super-concept or interface (SAbstractConcept) or fully qualified concept name"
}
```

#### `GET_SUB_CONCEPTS`
Returns all subconcepts of the specified concept in the specified languages or in all available languages: direct and indirect, abstract ones and the specified concept itself included. For an interface concept, the interfaces extending it and the concepts implementing it.
Returns a JSON array of concept info objects, or a path to a temporary JSON file if the data is large.

Parameters:
```
{
  "conceptRef": "Persistent reference of the concept (SAbstractConcept) or fully qualified concept name",
  "languageRefs": "Optional list of persistent references (SLanguage) or qualified names of the languages to search in."
}
```

#### `GET_ASSIGNABLE_CONCEPTS`
Returns all non-abstract concepts that can be assigned to a particular concept. Returns all non-abstract sub-concepts of the given concept (for an interface, every concrete concept implementing it, also through a super-concept); interface concepts are never returned. If the provided concept is non-abstract, it will be included too. Without `languageRefs` it searches every language in the repository.
Returns a JSON array of concept info objects, or a path to a temporary JSON file if the data is large.

Parameters:
```
{
  "conceptRef": "Persistent reference of the concept (SAbstractConcept) or fully qualified concept name",
  "languageRefs": "Optional list of persistent references (SLanguage) or qualified names of the languages to search in."
}
```

#### `GET_ALL_SUPERCONCEPTS`
Returns a transitive closure of super concepts and interface concepts for a given concept: one flat, unordered list without depth, the given concept itself excluded (`BaseConcept` included for a concept). Each record carries its own `superConcept` and `superInterfaces`, so every step of the inheritance path except the first can be read from the same result; the given concept's own `superConcept` and `superInterfaces` come from `mps_mcp_get_concept_details`. Returns a collection of concept info objects, or a path to a temporary JSON file if the data is large.

Parameters:
```
{
  "conceptRef": "Persistent reference of the concept (SAbstractConcept) or fully qualified concept name"
}
```
