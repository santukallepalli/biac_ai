import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OnedayworkComponent } from './onedaywork.component';

describe('OnedayworkComponent', () => {
  let component: OnedayworkComponent;
  let fixture: ComponentFixture<OnedayworkComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OnedayworkComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OnedayworkComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
