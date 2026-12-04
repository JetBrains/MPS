# S42 fixture step 4: writes the blueprint of the 11 data roots of mcp.study.kitchen.brunch. usage: brunch_data.py <out.json>
import json, sys
R="mcp.study.recipes.structure."
def P(**kw): return [{"name":k,"value":str(v)} for k,v in kw.items()]
ings=[("Flour","G"),("Milk","ML"),("Egg","PIECE"),("Sugar","G"),("Salt","G")]
def ing(n,u): return {"concept":R+"Ingredient","properties":P(name=n,unit=u)}
def step(t,m,uses):
    ch=[{"role":"uses","nodes":[{"concept":R+"IngredientRef","references":[{"role":"ingredient","target":u}]} for u in uses]}] if uses else []
    return {"concept":R+"Step","properties":P(text=t,minutes=m),"children":ch}
def recipe(n,s,steps): return {"concept":R+"Recipe","properties":P(name=n,servings=s),"children":[{"role":"steps","nodes":[step(*x) for x in steps]}]}
recipes=[
 ("Waffles",4,[("Mix flour, sugar and milk",5,["Flour","Sugar","Milk"]),("Rest the batter",10,[]),("Bake in the waffle iron",5,[])]),
 ("Scrambled Eggs",2,[("Beat the eggs",2,["Egg"]),("Stir in the milk",1,["Milk","Egg"])]),
 ("Scones",6,[("Rub the flour with butter",10,["Flour"]),("Bake",10,[])]),
 ("Porridge",1,[("Boil the milk",5,["Milk"]),("Stir in the oats",10,[]),("Sweeten",1,["Sugar"])]),
]
def cookbook(n,rs):
    ch=[{"role":"recipes","nodes":[{"concept":R+"RecipeRef","references":[{"role":"recipe","target":r}]} for r in rs]}] if rs else []
    return {"concept":R+"Cookbook","properties":P(name=n),"children":ch}
roots=[ing(*i) for i in ings]+[recipe(*r) for r in recipes]+[cookbook("Brunch",[r[0] for r in recipes]),cookbook("Empty Shelf",[])]
json.dump(roots,open(sys.argv[1],"w"),indent=1)
