<script>
  import { onMount } from 'svelte';
  import BoardColumn from './BoardColumn.svelte';
  import { boardService, columnService } from '../services/api';

  let boards = $state([]);
  let selectedBoard = $state(null);
  let columns = $state([]);
  let newBoardName = $state('');
  let isLoading = $state(false);

  async function fetchBoards() {
    isLoading = true;
    try {
      boards = await boardService.getAll();
      if (boards.length > 0 && !selectedBoard) {
        selectedBoard = boards[0];
        await fetchColumns(selectedBoard.id);
      }
    } catch (error) {
      console.error('Error fetching boards:', error);
    } finally {
      isLoading = false;
    }
  }

  async function fetchColumns(boardId) {
    isLoading = true;
    try {
      columns = await columnService.getByBoard(boardId);
    } catch (error) {
      console.error('Error fetching columns:', error);
    } finally {
      isLoading = false;
    }
  }

  async function createBoard() {
    if (!newBoardName.trim()) return;
    
    try {
      await boardService.create(newBoardName);
      newBoardName = '';
      await fetchBoards();
    } catch (error) {
      console.error('Error creating board:', error);
    }
  }

  async function selectBoard(board) {
    selectedBoard = board;
    await fetchColumns(board.id);
  }
  
  async function deleteBoard(boardId) {
    if (!confirm(`Delete board "${boards.find(b => b.id === boardId)?.name}"? This will delete all columns and tasks.`)) return;
    
    try {
      await boardService.delete(boardId);
      if (selectedBoard?.id === boardId) {
        selectedBoard = null;
        columns = [];
      }
      await fetchBoards();
    } catch (error) {
      console.error('Error deleting board:', error);
    }
  }

  onMount(() => {
    fetchBoards();
  });
</script>

<div class="max-w-5xl mx-auto bg-gruvbox-bg1 rounded-xl shadow-lg border-2 border-gruvbox-bg3 p-6 mb-8">
  <div class="flex flex-wrap gap-3 items-center mb-4 justify-center">
    <input
      type="text"
      bind:value={newBoardName}
      placeholder="Create a new board..."
      class="flex-1 px-4 py-3 bg-gruvbox-bg2 border-2 border-gruvbox-bg4 text-gruvbox-fg1 rounded-lg focus:outline-none focus:ring-2 focus:ring-gruvbox-yellow focus:border-gruvbox-yellow transition-all placeholder:text-gruvbox-gray"
      onkeydown={(e) => e.key === 'Enter' && createBoard()}
    />
    <button
      onclick={createBoard}
      class="px-6 py-3 bg-gruvbox-green text-gruvbox-bg hover:bg-gruvbox-green-light rounded-lg transition-all font-semibold shadow-md hover:shadow-lg transform hover:-translate-y-0.5"
    >
      Create Board
    </button>
  </div>

  {#if boards.length > 0}
    <div class="flex gap-2 flex-wrap">
      {#each boards as board}
        <div class="relative group">
          <button
            onclick={() => selectBoard(board)}
            class="px-5 py-2.5 rounded-lg transition-all font-medium shadow-sm {selectedBoard?.id === board.id 
              ? 'bg-gruvbox-yellow text-gruvbox-bg shadow-md' 
              : 'bg-gruvbox-bg2 text-gruvbox-fg1 hover:bg-gruvbox-bg3 border-2 border-gruvbox-bg4 hover:border-gruvbox-yellow'}"
          >
            {board.name}
          </button>
          {#if selectedBoard?.id === board.id}
            <button
              onclick={() => deleteBoard(board.id)}
              class="absolute -top-2 -right-2 bg-gruvbox-red hover:bg-gruvbox-red-light text-gruvbox-fg0 rounded-full p-1 shadow-md opacity-0 group-hover:opacity-100 transition-opacity"
              title="Delete board"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
              </svg>
            </button>
          {/if}
        </div>
      {/each}
    </div>
  {/if}
</div>

{#if isLoading}
  <div class="text-center py-20">
    <div class="inline-block animate-spin rounded-full h-12 w-12 border-4 border-gruvbox-yellow border-t-transparent"></div>
    <p class="mt-4 text-gruvbox-fg2 font-medium">Loading your boards...</p>
  </div>
{:else if selectedBoard}
  <div class="flex flex-wrap gap-6 pb-6 px-4 py-4 justify-center">
    {#each columns as column (column.id)}
      <BoardColumn {column} onrefresh={() => fetchColumns(selectedBoard.id)} />
    {/each}
  </div>
{:else}
  <div class="text-center text-gruvbox-fg3 py-20 bg-gruvbox-bg1 rounded-2xl shadow-lg border-2 border-dashed border-gruvbox-bg4">
    <p class="text-xl font-semibold text-gruvbox-fg1 mb-2">Ready to get organized?</p>
    <p class="text-gruvbox-fg3">Create your first board to start managing tasks</p>
  </div>
{/if}
