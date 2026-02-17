<script>
  import TaskCard from './TaskCard.svelte';
  import { taskService } from '../services/api';

  let { column, onrefresh } = $props();

  let tasks = $state([]);
  let newTaskTitle = $state('');
  let newTaskDescription = $state('');
  let showNewTask = $state(false);
  let isDragOver = $state(false);

  async function fetchTasks() {
    try {
      const response = await fetch(`http://localhost:8080/api/boardcolumns/${column.id}/tasks`);
      tasks = await response.json();
    } catch (error) {
      console.error('Error fetching tasks:', error);
    }
  }

  async function createTask() {
    if (!newTaskTitle.trim()) return;

    try {
      await taskService.create(column.id, newTaskTitle, newTaskDescription);
      newTaskTitle = '';
      newTaskDescription = '';
      showNewTask = false;
      await fetchTasks();
    } catch (error) {
      console.error('Error creating task:', error);
    }
  }

  async function moveTask(taskId, targetColumnId) {
    try {
      console.log('Moving task:', { taskId, to: targetColumnId });
      await taskService.move(taskId, targetColumnId);
      console.log('Task moved successfully');
      await fetchTasks();
      if (onrefresh) onrefresh();
    } catch (error) {
      console.error('Error moving task:', error);
    }
  }

  function handleDragOver(e) {
    e.preventDefault();
    isDragOver = true;
    e.dataTransfer.dropEffect = 'move';
  }

  function handleDragLeave(e) {
    const rect = e.currentTarget.getBoundingClientRect();
    const x = e.clientX;
    const y = e.clientY;
    
    if (x < rect.left || x >= rect.right || y < rect.top || y >= rect.bottom) {
      isDragOver = false;
    }
  }

  async function handleDrop(e) {
    e.preventDefault();
    e.stopPropagation();
    isDragOver = false;
    
    const taskId = e.dataTransfer.getData('text/plain');
    const sourceColumnId = e.dataTransfer.getData('columnId');
    
    console.log('Drop event:', { taskId, sourceColumnId, targetColumnId: column.id });
    
    if (taskId && sourceColumnId && sourceColumnId !== String(column.id)) {
      await moveTask(parseInt(taskId), column.id);
    }
  }

  $effect(() => {
    if (column) {
      fetchTasks();
    }
  });
</script>

<!-- svelte-ignore a11y_no_static_element_interactions -->
<div 
  class="flex-shrink-0 w-80 bg-gruvbox-bg1 rounded-xl p-4 transition-all shadow-md border-2 border-gruvbox-bg3 {isDragOver ? 'ring-4 ring-gruvbox-aqua ring-opacity-50 bg-gruvbox-bg2 scale-105 shadow-xl border-gruvbox-aqua' : ''}"
  ondragover={handleDragOver}
  ondragleave={handleDragLeave}
  ondrop={handleDrop}
>
  <div class="flex justify-between items-center mb-4">
    <h3 class="font-bold text-gruvbox-orange-light text-lg">
      {column.name}
    </h3>
    <span class="bg-gruvbox-blue text-gruvbox-fg0 text-xs px-3 py-1 rounded-full font-semibold shadow-sm">
      {tasks.length}
    </span>
  </div>

  <div class="space-y-3 mb-4 min-h-[120px]">
    {#each tasks as task (task.id)}
      <TaskCard {task} columnId={column.id} onrefresh={fetchTasks} />
    {/each}
    
    {#if tasks.length === 0 && !showNewTask}
      <div class="text-center text-gruvbox-gray py-12 text-sm border-2 border-dashed border-gruvbox-bg4 rounded-lg bg-gruvbox-bg2">
        Drop tasks here
      </div>
    {/if}
  </div>

  {#if showNewTask}
    <div class="bg-gruvbox-bg2 rounded-xl p-4 shadow-lg border-2 border-gruvbox-aqua">
      <input
        type="text"
        bind:value={newTaskTitle}
        placeholder="Task title..."
        class="w-full px-3 py-2 bg-gruvbox-bg text-gruvbox-fg1 border-2 border-gruvbox-bg4 rounded-lg mb-3 text-sm focus:outline-none focus:ring-2 focus:ring-gruvbox-yellow focus:border-transparent placeholder:text-gruvbox-gray"
        onkeydown={(e) => e.key === 'Enter' && !e.shiftKey && createTask()}
      />
      <textarea
        bind:value={newTaskDescription}
        placeholder="Add description (optional)..."
        class="w-full px-3 py-2 bg-gruvbox-bg text-gruvbox-fg1 border-2 border-gruvbox-bg4 rounded-lg mb-3 text-sm focus:outline-none focus:ring-2 focus:ring-gruvbox-yellow focus:border-transparent resize-none placeholder:text-gruvbox-gray"
        rows="2"
      ></textarea>
      <div class="flex gap-2">
        <button
          onclick={createTask}
          class="flex-1 px-3 py-2 bg-gruvbox-green hover:bg-gruvbox-green-light text-gruvbox-bg text-sm rounded-lg font-medium shadow-md"
        >
          Add Task
        </button>
        <button
          onclick={() => { showNewTask = false; newTaskTitle = ''; newTaskDescription = ''; }}
          class="px-3 py-2 bg-gruvbox-bg3 text-gruvbox-fg1 hover:bg-gruvbox-bg4 text-sm rounded-lg font-medium"
        >
          Cancel
        </button>
      </div>
    </div>
  {:else}
    <button
      onclick={() => showNewTask = true}
      class="w-full py-3 text-gruvbox-fg2 hover:text-gruvbox-yellow-light hover:bg-gruvbox-bg2 rounded-lg text-sm font-medium border-2 border-dashed border-gruvbox-bg4 hover:border-gruvbox-yellow transition-all"
    >
      + Add task
    </button>
  {/if}
</div>
