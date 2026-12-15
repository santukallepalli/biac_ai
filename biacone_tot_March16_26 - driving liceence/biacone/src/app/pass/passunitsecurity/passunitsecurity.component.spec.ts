import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassunitsecurityComponent } from './passunitsecurity.component';

describe('PassunitsecurityComponent', () => {
  let component: PassunitsecurityComponent;
  let fixture: ComponentFixture<PassunitsecurityComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassunitsecurityComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassunitsecurityComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
