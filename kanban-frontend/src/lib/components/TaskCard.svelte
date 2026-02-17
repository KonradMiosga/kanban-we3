<script>
  import { taskService } from '../services/api';
  
  let { task, columnId, onrefresh } = $props();
  
  let isDragging = $state(false);
  let isEditing = $state(false);
  let editTitle = $derived(task.title);
  let editDescription = $derived(task.description || '');

  function handleDragStart(e) {
    isDragging = true;
    e.dataTransfer.effectAllowed = 'move';
    e.dataTransfer.setData('text/plain', String(task.id));
    e.dataTransfer.setData('columnId', String(columnId));
    console.log('Drag started:', { taskId: task.id, columnId });
  }

  function handleDragEnd() {
    isDragging = false;
    console.log('Drag ended');
  }
  
  function startEdit() {
    isEditing = true;
    editTitle = task.title;
    editDescription = task.description || '';
  }
  
  function cancelEdit() {
    isEditing = false;
    editTitle = task.title;
    editDescription = task.description || '';
  }
  
  async function saveEdit() {
    if (!editTitle.trim()) return;
    
    try {
      await taskService.update(task.id, editTitle, editDescription);
      task.title = editTitle;
      task.description = editDescription;
      isEditing = false;
      if (onrefresh) onrefresh();
    } catch (error) {
      console.error('Error updating task:', error);
    }
  }
  
  async function deleteTask() {
    if (!confirm(`Delete task "${task.title}"?`)) return;
    
    try {
      await taskService.delete(task.id);
      if (onrefresh) onrefresh();
    } catch (error) {
      console.error('Error deleting task:', error);
    }
  }
</script>

{#if isEditing}
  <div class="bg-gruvbox-bg1 rounded-xl p-4 shadow-xl border-2 border-gruvbox-yellow">
    <input
      type="text"
      bind:value={editTitle}
      placeholder="Task title..."
      class="w-full px-3 py-2 bg-gruvbox-bg text-gruvbox-fg1 border-2 border-gruvbox-bg4 rounded-lg mb-3 text-sm focus:outline-none focus:ring-2 focus:ring-gruvbox-yellow focus:border-transparent font-medium placeholder:text-gruvbox-gray"
      onkeydown={(e) => e.key === 'Enter' && !e.shiftKey && saveEdit()}
    />
    <textarea
      bind:value={editDescription}
      placeholder="Add description (optional)..."
      class="w-full px-3 py-2 bg-gruvbox-bg text-gruvbox-fg1 border-2 border-gruvbox-bg4 rounded-lg mb-3 text-sm focus:outline-none focus:ring-2 focus:ring-gruvbox-yellow focus:border-transparent resize-none placeholder:text-gruvbox-gray"
      rows="2"
    ></textarea>
    <div class="flex gap-2">
      <button
        onclick={saveEdit}
        class="flex-1 px-3 py-2 bg-gruvbox-green hover:bg-gruvbox-green-light text-gruvbox-bg text-xs rounded-lg font-medium shadow-md"
      >
        Save
      </button>
      <button
        onclick={cancelEdit}
        class="px-3 py-2 bg-gruvbox-bg3 text-gruvbox-fg1 hover:bg-gruvbox-bg4 text-xs rounded-lg font-medium"
      >
        Cancel
      </button>
    </div>
  </div>
{:else}
  <!-- svelte-ignore a11y_no_static_element_interactions -->
  <div
    draggable="true"
    ondragstart={handleDragStart}
    ondragend={handleDragEnd}
    class="bg-gruvbox-bg2 rounded-xl p-4 shadow-md hover:shadow-xl transition-all cursor-move border-2 border-gruvbox-bg3 hover:border-gruvbox-aqua {isDragging ? 'opacity-50 rotate-2' : ''} group relative overflow-hidden"
  >
    <div class="absolute top-0 left-0 w-1 h-full bg-gruvbox-orange"></div>
    <div class="flex justify-between items-start mb-2 ml-2">
      <h4 class="font-semibold text-gruvbox-fg1 text-sm flex-1 pr-2">{task.title}</h4>
      <div class="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
        <button
          onclick={startEdit}
          class="text-gruvbox-blue-light hover:text-gruvbox-aqua-light hover:bg-gruvbox-bg3 p-1.5 rounded-lg transition-all"
          title="Edit task"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
            <path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.379-2.83-2.828z" />
          </svg>
        </button>
        <button
          onclick={deleteTask}
          class="text-gruvbox-red-light hover:text-gruvbox-orange-light hover:bg-gruvbox-bg3 p-1.5 rounded-lg transition-all"
          title="Delete task"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clip-rule="evenodd" />
          </svg>
        </button>
      </div>
    </div>
    {#if task.description}
      <p class="text-xs text-gruvbox-fg3 ml-2 leading-relaxed">{task.description}</p>
    {/if}
  </div>
{/if}
