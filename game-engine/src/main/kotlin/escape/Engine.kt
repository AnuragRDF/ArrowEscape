package escape

import kotlin.random.Random

data class Cell(val x:Int,val y:Int) { operator fun plus(d:Direction)=Cell(x+d.dx,y+d.dy) }
enum class Direction(val dx:Int,val dy:Int) { UP(0,-1), DOWN(0,1), LEFT(-1,0), RIGHT(1,0) }
data class Arrow(val id:Int,val cells:List<Cell>,val direction:Direction)
data class Puzzle(val size:Int,val arrows:List<Arrow>,val seed:Long)
object Engine {
    fun inside(c:Cell,n:Int)=c.x in 0 until n && c.y in 0 until n
    fun valid(p:Puzzle):Boolean {
        val all=p.arrows.flatMap{it.cells}
        return p.size>0 && p.arrows.isNotEmpty() && all.size==all.toSet().size && p.arrows.map{it.id}.distinct().size==p.arrows.size && p.arrows.all { a ->
            a.cells.isNotEmpty() && a.cells.all{inside(it,p.size)} && a.cells.zipWithNext().all{(x,y)->kotlin.math.abs(x.x-y.x)+kotlin.math.abs(x.y-y.y)==1} && (a.cells.size==1 || a.cells[a.cells.lastIndex-1]+a.direction==a.cells.last()) && ray(a,p.size).none{it in a.cells}
        }
    }
    fun ray(a:Arrow,n:Int):List<Cell> { val r=mutableListOf<Cell>(); var c=a.cells.last()+a.direction; while(inside(c,n)){r.add(c);c+=a.direction};return r }
    fun canEscape(a:Arrow,board:List<Arrow>,n:Int):Boolean { val occupied=board.filter{it.id!=a.id}.flatMap{it.cells}.toHashSet();return ray(a,n).none{it in occupied} }
    fun solve(p:Puzzle):List<Int>? { if(!valid(p))return null;val remaining=p.arrows.toMutableList();val result=mutableListOf<Int>();while(remaining.isNotEmpty()){val a=remaining.firstOrNull{canEscape(it,remaining,p.size)}?:return null;result.add(a.id);remaining.remove(a)};return result }
    // Body slides along its own cells and then along the head ray. No new cells outside that union are swept.
    fun generate(seed:Long,size:Int,count:Int,maxLength:Int=5):Puzzle {
        require(size>=2 && count in 1..size*size && maxLength>=1)
        val r=Random(seed);val arrows=mutableListOf<Arrow>();val used=hashSetOf<Cell>()
        repeat(count){id->
            var chosen:Arrow?=null
            repeat(100){
                if(chosen==null){
                    val head=Cell(r.nextInt(size),r.nextInt(size));val d=Direction.entries.random(r)
                    if(head !in used){
                        val body=mutableListOf(head); val target=r.nextInt(1,maxLength+1)
                        repeat(target-1){ step->
                            val options=if(step==0) listOf(Cell(head.x-d.dx,head.y-d.dy)) else Direction.entries.map{body.last()+it}
                            val next=options.filter{inside(it,size)&&it !in used&&it !in body}.randomOrNull(r)
                            if(next!=null && (step==0 || body.size>1))body.add(next)
                        }
                        val a=Arrow(id,body.reversed(),d)
                        if(ray(a,size).none{it in body} && canEscape(a,arrows,size))chosen=a
                    }
                }
            }
            if(chosen==null){ // Exhaustive single-cell fallback; may stop early if saturated.
                outer@ for(y in 0 until size)for(x in 0 until size)if(Cell(x,y) !in used)for(d in Direction.entries){val a=Arrow(id,listOf(Cell(x,y)),d);if(canEscape(a,arrows,size)){chosen=a;break@outer}}
            }
            chosen?.let{arrows.add(it);used.addAll(it.cells)}
        }
        return Puzzle(size,arrows,seed)
    }
    fun level(i:Int):Puzzle { require(i in 1..1000);val n=when(i){in 1..50->4+i/26;in 51..200->6+(i-51)/75;in 201..450->8+(i-201)/125;in 451..700->10+(i-451)/84;else->14+(i-701)/100};val count=(4+(i-1)/10).coerceAtMost(n*n/2);return generate(197003L+i*7919L,n,count,if(i<=5)1 else if(i<=50)3 else 5) }
}
data class Game(val puzzle:Puzzle,val removed:List<Int> = emptyList(),val mistakes:Int=0,val hints:Int=0){
    val remaining get()=puzzle.arrows.filter{it.id !in removed}
    val complete get()=remaining.isEmpty()
    fun tap(id:Int):Game {val a=remaining.firstOrNull{it.id==id}?:return this;return if(Engine.canEscape(a,remaining,puzzle.size))copy(removed=removed+id) else copy(mistakes=mistakes+1)}
    fun undo()=if(removed.isEmpty())this else copy(removed=removed.dropLast(1))
    fun hint()=remaining.firstOrNull{Engine.canEscape(it,remaining,puzzle.size)}?.id
    fun stars()=if(mistakes==0&&hints==0)3 else if(mistakes<=2&&hints<=1)2 else 1
}
