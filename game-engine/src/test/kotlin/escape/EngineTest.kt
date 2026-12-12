package escape
import kotlin.test.*
class EngineTest {
 @Test fun allLevels(){for(i in 1..1000){val p=Engine.level(i);assertNotNull(Engine.solve(p));assertEquals(p,Engine.level(i))}}
 @Test fun collision(){val p=Puzzle(3,listOf(Arrow(0,listOf(Cell(0,0)),Direction.RIGHT),Arrow(1,listOf(Cell(1,0)),Direction.UP)),0);val g=Game(p);assertEquals(1,g.tap(0).mistakes);assertTrue(g.tap(1).tap(0).complete);assertEquals(g,g.tap(1).undo())}
}
