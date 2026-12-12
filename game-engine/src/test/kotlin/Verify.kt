import escape.*
fun main(){
 val hashes=hashSetOf<String>();var min=999;var max=0
 for(i in 1..1000){val p=Engine.level(i);check(Engine.valid(p));val s=Engine.solve(p)?:error("unsolved $i");var g=Game(p);for(id in s)g=g.tap(id);check(g.complete&&g.mistakes==0);check(p==Engine.level(i));check(hashes.add(p.size.toString()+p.arrows.map{it.cells.toString()+it.direction}.sorted()));min=minOf(min,p.arrows.size);max=maxOf(max,p.arrows.size)}
 println("PASS: 1000 unique deterministic levels, solver and replay; arrow count $min..$max")
 for(i in 1..10000){val p=Engine.generate(i.toLong(),4+i%9,(4+i%20).coerceAtMost((4+i%9)*(4+i%9)),4);check(Engine.solve(p)!=null)}
 println("PASS: 10000 additional generator seeds")
 val p=Puzzle(3,listOf(Arrow(0,listOf(Cell(0,0)),Direction.RIGHT),Arrow(1,listOf(Cell(1,0)),Direction.UP)),0);val g=Game(p);check(g.tap(0).mistakes==1);check(g.tap(1).undo()==g);check(g.tap(1).tap(0).complete);check(g.hint()==1)
 val dead=Puzzle(2,listOf(Arrow(0,listOf(Cell(0,0)),Direction.RIGHT),Arrow(1,listOf(Cell(1,0)),Direction.LEFT)),0);check(Engine.solve(dead)==null)
 println("PASS: blocked taps, undo, hint, completion, cyclic dependency rejection")
 check(ThemeRules.free==setOf(0,1,2,3));check(ThemeRules.migrate(setOf(0,1,2,3,4,5))==(0..6).toSet())
 check(ThemeRules.select(4,299,ThemeRules.free)==null);val selection=ThemeRules.select(4,300,ThemeRules.free)!!;check(selection.coins==0&&4 in selection.owned);check(ThemeRules.select(4,0,selection.owned)!!.coins==0);check(ThemeRules.select(7,999,selection.owned)==null)
 check(ThemeRules.dailyGiftAvailable("2026-12-12",null));check(!ThemeRules.dailyGiftAvailable("2026-12-12","2026-12-12"));check(!ThemeRules.dailyGiftAvailable("2026-12-11","2026-12-12"));println("PASS: free themes, legacy ownership, purchases, invalid IDs, daily gift guards")
}
