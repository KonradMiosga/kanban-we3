<script>
  import KanbanBoard from './lib/components/KanbanBoard.svelte'
</script>

<main class="min-h-screen bg-gruvbox-bg">
  <div class="container mx-auto px-4 py-8 max-w-7xl">
    <header class="mb-8 text-center">
      <h1 class="text-5xl font-bold text-gruvbox-yellow-light mb-2">
        Kanban Board
      </h1>
      <p class="text-gruvbox-fg3 text-base">Organize your workflow</p>
    </header>
    <KanbanBoard />
  </div>
</main>
