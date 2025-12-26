# 🔍 Diagnóstico del Calendario

## 📊 Estado Actual

### Android
- **Endpoint llamado**: `GET /api/public/events`
- **Ruta configurada en `api.php`**: ✅ `Route::get('events', [EventController::class, 'publicIndex']);`
- **Método esperado en EventController**: `publicIndex()`

### Logs Implementados
El ViewModel tiene logs detallados que mostrarán:
- ✅ Llamada al API
- ✅ Respuesta recibida
- ✅ Eventos mapeados
- ✅ Errores si los hay

---

## 🔧 Posibles Problemas

### 1. **EventController no tiene método `publicIndex()`**
El controller podría no tener este método implementado o estar devolviendo formato incorrecto.

### 2. **Datos vacíos en la base de datos**
No hay eventos creados en la tabla `events`.

### 3. **Formato de respuesta incorrecto**
El controller devuelve un formato diferente al esperado por Android.

---

## ✅ Solución Recomendada

### EventController.php - Método `publicIndex()`

```php
<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Event;
use Illuminate\Http\Request;

class EventController extends Controller
{
    /**
     * Obtener eventos públicos (sin autenticación)
     * Endpoint: GET /api/public/events
     */
    public function publicIndex(Request $request)
    {
        try {
            $query = Event::query()
                ->with(['magister', 'room', 'staff']) // Cargar relaciones
                ->orderBy('start', 'asc');

            // Filtros opcionales
            if ($request->filled('start')) {
                $query->where('start', '>=', $request->start);
            }

            if ($request->filled('end')) {
                $query->where('end', '<=', $request->end);
            }

            if ($request->filled('magister_id')) {
                $query->where('magister_id', $request->magister_id);
            }

            if ($request->filled('room_id')) {
                $query->where('room_id', $request->room_id);
            }

            $events = $query->get();

            return response()->json([
                'status' => 'success',
                'data' => $events,
            ], 200);

        } catch (\Exception $e) {
            \Log::error('Error en publicIndex de eventos: ' . $e->getMessage());

            return response()->json([
                'status' => 'error',
                'message' => 'Error al cargar eventos: ' . $e->getMessage(),
            ], 500);
        }
    }

    /**
     * Obtener eventos para usuarios autenticados
     * Endpoint: GET /api/events
     */
    public function index(Request $request)
    {
        try {
            $query = Event::query()
                ->with(['magister', 'room', 'staff'])
                ->orderBy('start', 'asc');

            // Filtros opcionales
            if ($request->filled('start')) {
                $query->where('start', '>=', $request->start);
            }

            if ($request->filled('end')) {
                $query->where('end', '<=', $request->end);
            }

            $events = $query->paginate(50);

            return response()->json($events, 200);

        } catch (\Exception $e) {
            \Log::error('Error en index de eventos: ' . $e->getMessage());

            return response()->json([
                'message' => 'Error al cargar eventos',
                'error' => $e->getMessage(),
            ], 500);
        }
    }

    /**
     * Crear un nuevo evento
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'description' => 'nullable|string',
            'start' => 'required|date',
            'end' => 'required|date|after:start',
            'magister_id' => 'nullable|exists:magisters,id',
            'room_id' => 'nullable|exists:rooms,id',
            'staff_id' => 'nullable|exists:staff,id',
            'color' => 'nullable|string|max:20',
        ]);

        $event = Event::create($validated);
        $event->load(['magister', 'room', 'staff']);

        return response()->json([
            'message' => 'Evento creado correctamente.',
            'event' => $event,
        ], 201);
    }

    /**
     * Actualizar un evento
     */
    public function update(Request $request, Event $event)
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'description' => 'nullable|string',
            'start' => 'required|date',
            'end' => 'required|date|after:start',
            'magister_id' => 'nullable|exists:magisters,id',
            'room_id' => 'nullable|exists:rooms,id',
            'staff_id' => 'nullable|exists:staff,id',
            'color' => 'nullable|string|max:20',
        ]);

        $event->update($validated);
        $event->load(['magister', 'room', 'staff']);

        return response()->json([
            'message' => 'Evento actualizado correctamente.',
            'event' => $event,
        ], 200);
    }

    /**
     * Eliminar un evento
     */
    public function destroy(Event $event)
    {
        $event->delete();

        return response()->json([
            'message' => 'Evento eliminado correctamente.',
        ], 200);
    }

    /**
     * Obtener eventos para el calendario móvil
     * Endpoint: GET /api/calendario
     */
    public function calendario(Request $request)
    {
        try {
            $events = Event::with(['magister', 'room', 'staff'])
                ->orderBy('start', 'asc')
                ->get()
                ->map(function ($event) {
                    return [
                        'id' => $event->id,
                        'title' => $event->title,
                        'description' => $event->description,
                        'start' => $event->start,
                        'end' => $event->end,
                        'color' => $event->color ?? '#005187',
                        'magister' => $event->magister ? [
                            'id' => $event->magister->id,
                            'name' => $event->magister->nombre,
                        ] : null,
                        'room' => $event->room ? [
                            'id' => $event->room->id,
                            'name' => $event->room->name,
                            'location' => $event->room->location,
                        ] : null,
                        'staff' => $event->staff ? [
                            'id' => $event->staff->id,
                            'name' => $event->staff->name,
                        ] : null,
                    ];
                });

            return response()->json([
                'status' => 'success',
                'data' => $events,
            ], 200);

        } catch (\Exception $e) {
            \Log::error('Error en calendario: ' . $e->getMessage());

            return response()->json([
                'status' => 'error',
                'message' => 'Error al cargar calendario',
            ], 500);
        }
    }
}
```

---

## 📝 Modelo Event.php

Asegúrate de que el modelo tenga las relaciones correctas:

```php
<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Event extends Model
{
    protected $fillable = [
        'title',
        'description',
        'start',
        'end',
        'magister_id',
        'room_id',
        'staff_id',
        'color',
    ];

    protected $casts = [
        'start' => 'datetime',
        'end' => 'datetime',
    ];

    // Relaciones
    public function magister()
    {
        return $this->belongsTo(Magister::class);
    }

    public function room()
    {
        return $this->belongsTo(Room::class);
    }

    public function staff()
    {
        return $this->belongsTo(Staff::class);
    }
}
```

---

## 🧪 Cómo Probar

1. **Verifica los logs en Android**:
   - Filtra por `CalendarViewModel` en Logcat
   - Busca `🚀 INICIANDO CARGA DE DATOS`
   - Verifica si muestra error o datos

2. **Prueba el endpoint manualmente**:
   ```bash
   GET https://webfen-production-e638.up.railway.app/api/public/events
   ```

3. **Verifica que hay datos en la BD**:
   ```sql
   SELECT * FROM events LIMIT 5;
   ```

---

## 🎯 Próximos Pasos

1. ✅ Actualizar `EventController.php` con el método `publicIndex()`
2. ✅ Verificar que el modelo `Event` tiene las relaciones
3. ✅ Crear algunos eventos de prueba si la tabla está vacía
4. ✅ Probar la app Android y revisar los logs

---

## 📊 Formato Esperado por Android

```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "title": "Clase de Economía",
      "description": "Introducción a la microeconomía",
      "start": "2025-10-22T10:00:00.000000Z",
      "end": "2025-10-22T12:00:00.000000Z",
      "color": "#10b981",
      "magister": {
        "id": 1,
        "nombre": "Gestión de Sistemas de Salud"
      },
      "room": {
        "id": 1,
        "name": "Sala A",
        "location": "Edificio Principal"
      },
      "staff": {
        "id": 1,
        "name": "Dr. Juan Pérez"
      }
    }
  ]
}
```

